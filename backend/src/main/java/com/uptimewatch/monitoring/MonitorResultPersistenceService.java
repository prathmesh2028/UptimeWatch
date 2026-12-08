package com.uptimewatch.monitoring;

import com.uptimewatch.entity.Monitor;
import com.uptimewatch.entity.MonitorCheck;
import com.uptimewatch.repository.MonitorCheckRepository;
import com.uptimewatch.repository.MonitorRepository;
import com.uptimewatch.service.ActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class MonitorResultPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(MonitorResultPersistenceService.class);

    private static final int FAILURE_THRESHOLD = 2;
    private static final int RECOVERY_THRESHOLD = 2;

    private final MonitorCheckRepository monitorCheckRepository;
    private final MonitorRepository monitorRepository;
    private final IncidentService incidentService;
    private final ActivityService activityService;

    public MonitorResultPersistenceService(MonitorCheckRepository monitorCheckRepository,
                                          MonitorRepository monitorRepository,
                                          IncidentService incidentService,
                                          ActivityService activityService) {
        this.monitorCheckRepository = monitorCheckRepository;
        this.monitorRepository = monitorRepository;
        this.incidentService = incidentService;
        this.activityService = activityService;
    }

    @Transactional
    public void persistCheckResult(UUID monitorId, UUID userId, UUID checkRunId,
                                   MonitoringResult result, LocalDateTime checkedAt) {
        if (monitorCheckRepository.existsByCheckRunId(checkRunId)) {
            logger.warn("Check run ID already exists, skipping persistence: {}", checkRunId);
            return;
        }

        MonitorCheck check = MonitorCheck.create(
                monitorId,
                userId,
                checkRunId,
                checkedAt,
                LocalDateTime.now(),
                Long.valueOf(result.getResponseTimeMs()),
                result.getHttpStatusCode().orElse(null),
                result.getResult(),
                result.getErrorCode().map(Enum::name).orElse(null),
                result.getErrorMessage().orElse(null)
        );

        monitorCheckRepository.save(check);

        updateMonitorState(monitorId, result, checkedAt);
    }

    private void updateMonitorState(UUID monitorId, MonitoringResult result, LocalDateTime checkedAt) {
        Optional<Monitor> monitorOpt = monitorRepository.findById(monitorId);
        if (monitorOpt.isEmpty()) {
            logger.warn("Monitor not found for check result: {}", monitorId);
            return;
        }

        Monitor monitor = monitorOpt.get();

        monitor.setLastCheckedAt(checkedAt);
        monitor.setLastResponseTimeMs(Long.valueOf(result.getResponseTimeMs()));

        if (result.isSuccess()) {
            handleSuccessfulCheck(monitor, checkedAt);
        } else {
            handleFailedCheck(monitor, checkedAt, result);
        }

        scheduleNextCheck(monitor);

        monitorRepository.save(monitor);
    }

    private void handleSuccessfulCheck(Monitor monitor, LocalDateTime checkedAt) {
        monitor.setLastSuccessAt(checkedAt);
        monitor.setConsecutiveSuccesses(monitor.getConsecutiveSuccesses() + 1);
        monitor.setConsecutiveFailures(0);
        monitor.setFirstFailureAt(null);

        MonitorStatus currentStatus = monitor.getMonitorStatus();

        if (currentStatus == MonitorStatus.PENDING) {
            monitor.setMonitorStatus(MonitorStatus.UP);
            logger.info("Monitor transitioned from PENDING to UP: {}", monitor.getId());
        } else if (currentStatus == MonitorStatus.DOWN) {
            if (monitor.getConsecutiveSuccesses() >= RECOVERY_THRESHOLD) {
                monitor.setMonitorStatus(MonitorStatus.UP);
                incidentService.resolveIncident(monitor.getId());
                activityService.recordMonitorRecovered(monitor.getUserId(), monitor.getId(), monitor.getName());
                logger.info("Monitor recovered from DOWN to UP: {}", monitor.getId());
            }
        }
    }

    private void handleFailedCheck(Monitor monitor, LocalDateTime checkedAt, MonitoringResult result) {
        monitor.setConsecutiveFailures(monitor.getConsecutiveFailures() + 1);
        monitor.setConsecutiveSuccesses(0);

        if (monitor.getFirstFailureAt() == null) {
            monitor.setFirstFailureAt(checkedAt);
        }

        MonitorStatus currentStatus = monitor.getMonitorStatus();

        if (currentStatus == MonitorStatus.PENDING || currentStatus == MonitorStatus.UP) {
            if (monitor.getConsecutiveFailures() >= FAILURE_THRESHOLD) {
                monitor.setMonitorStatus(MonitorStatus.DOWN);
                String reason = result.getErrorMessage().orElse("Website check failed");
                incidentService.createIncident(monitor.getId(), monitor.getUserId(), reason, reason);
                activityService.recordMonitorDown(monitor.getUserId(), monitor.getId(), monitor.getName());
                logger.info("Monitor transitioned to DOWN: {}", monitor.getId());
            }
        }
    }

    private void scheduleNextCheck(Monitor monitor) {
        if (!monitor.getEnabled()) {
            monitor.setNextCheckAt(null);
            monitor.setMonitorStatus(MonitorStatus.PAUSED);
            return;
        }

        LocalDateTime nextCheck = LocalDateTime.now().plusSeconds(monitor.getCheckIntervalSeconds());
        monitor.setNextCheckAt(nextCheck);
    }
}
