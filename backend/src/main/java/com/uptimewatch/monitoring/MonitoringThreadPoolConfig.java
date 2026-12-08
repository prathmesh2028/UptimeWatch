package com.uptimewatch.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class MonitoringThreadPoolConfig {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringThreadPoolConfig.class);

    @Value("${monitoring.worker.concurrency:10}")
    private int workerConcurrency;

    @Value("${monitoring.batch.size:25}")
    private int batchSize;

    @Bean(name = "monitoringTaskExecutor")
    public Executor monitoringTaskExecutor() {
        logger.info("Initializing monitoring task executor with concurrency: {}", workerConcurrency);

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(workerConcurrency);
        executor.setMaxPoolSize(workerConcurrency);
        executor.setQueueCapacity(batchSize);
        executor.setThreadNamePrefix("monitoring-worker-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

        return executor;
    }
}
