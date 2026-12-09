# Codebase Map

## Frontend

| File Path | Responsibility |
|-----------|---------------|
| `src/main.jsx` | React entry point, renders App |
| `src/App.jsx` | React Router setup, route definitions |
| `src/context/AuthContext.jsx` | Global authentication state |
| `src/pages/Login.jsx` | Login page UI and form |
| `src/pages/Register.jsx` | Registration page UI and form |
| `src/pages/Dashboard.jsx` | Main dashboard page |
| `src/components/dashboard/MonitorCard.jsx` | Individual monitor display |
| `src/components/dashboard/AddMonitorModal.jsx` | Monitor creation modal |
| `src/components/dashboard/DashboardStats.jsx` | Statistics cards |
| `src/components/dashboard/RecentActivity.jsx` | Activity timeline |
| `src/services/api.js` | Configured Axios instance |
| `src/services/authService.js` | Authentication API calls |
| `src/services/monitorService.js` | Monitor CRUD APIs |
| `src/hooks/useMonitors.js` | Monitor list state |
| `src/hooks/useDashboardSummary.js` | Dashboard statistics state |
| `src/components/ui/RelativeTime.jsx` | Dynamic relative time display |

## Backend

### Configuration
| File Path | Responsibility |
|-----------|---------------|
| `UptimeWatchApplication.java` | Main application, @EnableScheduling |
| `SecurityConfig.java` | Spring Security, CORS, CSRF |
| `JwtSecretValidator.java` | Validates JWT secret on startup |
| `application.yml` | Spring configuration |

### Controllers
| File Path | Responsibility |
|-----------|---------------|
| `AuthController.java` | POST /api/auth/* (register, login, logout, me) |
| `MonitorController.java` | Monitor CRUD (POST, GET, PUT, DELETE, pause, resume) |
| `DashboardController.java` | GET /api/dashboard/summary |
| `ActivityController.java` | Activity event endpoints |
| `IncidentController.java` | Incident endpoints |
| `MonitorCheckController.java` | Check history endpoints |

### Services
| File Path | Responsibility |
|-----------|---------------|
| `AuthService.java` | Authentication business logic |
| `MonitorService.java` | Monitor CRUD, activity recording |
| `ActivityService.java` | Activity event management |
| `DashboardService.java` | Statistics aggregation |

### Security
| File Path | Responsibility |
|------|---------------|
| `JwtService.java` | JWT generation, signing, validation |
| `CookieBearerTokenResolver.java` | Extract JWT from cookie |
| `JwtSessionValidationFilter.java` | Validate JWT and Redis session |
| `RedisJwtSessionStore.java` | Redis session CRUD |

### Monitoring
| File Path | Responsibility |
|-----------|---------------|
| `MonitoringScheduler.java` | Background scheduler @Scheduled |
| `MonitorClaimService.java` | PostgreSQL row locking SKIP LOCKED |
| `MonitorExecutionService.java` | Check execution, thread pool |
| `MonitorResultPersistenceService.java` | Result persistence, state machine |
| `IncidentService.java` | Incident lifecycle management |
| `HttpMonitoringClient.java` | HTTP health check execution |
| `SafeUrlValidator.java` | SSRF protection, DNS rebinding prevention |
| `WorkerHeartbeatService.java` | Worker heartbeat lifecycle |

### Entities
| File Path | Responsibility |
|-----------|---------------|
| `User.java` | User JPA entity |
| `Monitor.java` | Monitor JPA entity |
| `ActivityEvent.java` | Activity event JPA entity |
| `MonitorCheck.java` | Monitor check JPA entity |
| `Incident.java` | Incident JPA entity |
| `WorkerHeartbeat.java` | Worker heartbeat JPA entity |

### Repositories
| File Path | Responsibility |
|-----------|---------------|
| `UserRepository.java` | User CRUD and queries |
| `MonitorRepository.java` | Monitor CRUD, user-scoped queries |
| `ActivityEventRepository.java` | Activity event queries |
| `MonitorCheckRepository.java` | Check history, statistics |
| `IncidentRepository.java` | Incident queries |
| `WorkerHeartbeatRepository.java` | Worker heartbeat CRUD |

## Database

| File Path | Responsibility |
|-----------|---------------|
| `V1__create_uptimewatch_schema.sql` | Create schema |
| `V2__create_users_table.sql` | Create users table |
| `V3__create_monitors_table.sql` | Create monitors table |
| `V4__create_activity_events_table.sql` | Create activity_events table |
| `V5__create_user_preferences_table.sql` | Create user_preferences table |
| `V6__alter_activity_events_metadata_column.sql` | Alter metadata type |
| `V7__add_monitoring_fields_to_monitors.sql` | Add monitoring fields |
| `V8__create_monitor_checks_table.sql` | Create monitor_checks table |
| `V9__create_incidents_table.sql` | Create incidents table |
| `V10__create_worker_heartbeat_table.sql` | Create worker_heartbeat table |

## Feature-to-File Mapping

| Feature | Key Files |
|---------|----------|
| **User Registration** | Register.jsx, AuthController.java, AuthService.java, UserRepository.java |
| **User Login** | Login.jsx, AuthController.java, AuthService.java, JwtService.java, RedisJwtSessionStore.java |
| **JWT Generation** | JwtService.java, JwtSecretValidator.java |
| **Redis Session** | RedisJwtSessionStore.java, JwtSession.java |
| **Monitor CRUD** | MonitorService.java, MonitorController.java, MonitorRepository.java |
| **Monitor Checking** | MonitoringScheduler.java, MonitorClaimService.java, HttpMonitoringClient.java |
| **Response Time** | HttpMonitoringClient.java, MonitorCheck.java |
| **Uptime Calculation** | DashboardService.java, MonitorCheckRepository.java |
| **Incident Management** | IncidentService.java, MonitorResultPersistenceService.java |
| **Dashboard Stats** | DashboardService.java, DashboardController.java |

---

For technology definitions, see [TECHNOLOGY_STACK.md](./TECHNOLOGY_STACK.md)
