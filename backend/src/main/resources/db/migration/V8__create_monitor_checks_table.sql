-- Create the monitor_checks table in the uptimewatch schema
SET search_path TO uptimewatch;

CREATE TABLE IF NOT EXISTS monitor_checks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    monitor_id UUID NOT NULL,
    user_id UUID NOT NULL,
    check_run_id UUID NOT NULL,
    checked_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ NOT NULL,
    response_time_ms BIGINT,
    http_status_code INTEGER,
    result VARCHAR(20) NOT NULL,
    error_code VARCHAR(50),
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_monitor_checks_monitor_id
        FOREIGN KEY (monitor_id)
        REFERENCES monitors(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_monitor_checks_user_id
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_monitor_checks_result CHECK (result IN ('UP', 'DOWN'))
);

-- Create unique constraint on check_run_id to prevent duplicate checks
CREATE UNIQUE INDEX IF NOT EXISTS idx_monitor_checks_check_run_id ON monitor_checks (check_run_id);

-- Create index on monitor_id for monitor-specific queries
CREATE INDEX IF NOT EXISTS idx_monitor_checks_monitor_id ON monitor_checks (monitor_id);

-- Create index on user_id for user-specific queries
CREATE INDEX IF NOT EXISTS idx_monitor_checks_user_id ON monitor_checks (user_id);

-- Create index on checked_at for sorting and time-based queries
CREATE INDEX IF NOT EXISTS idx_monitor_checks_checked_at ON monitor_checks (checked_at DESC);

-- Create composite index on monitor_id and checked_at for efficient monitor history queries
CREATE INDEX IF NOT EXISTS idx_monitor_checks_monitor_checked ON monitor_checks (monitor_id, checked_at DESC);

-- Create composite index on user_id and checked_at for efficient user statistics queries
CREATE INDEX IF NOT EXISTS idx_monitor_checks_user_checked ON monitor_checks (user_id, checked_at DESC);

-- Create index on result for filtering
CREATE INDEX IF NOT EXISTS idx_monitor_checks_result ON monitor_checks (result);

-- Create index on created_at for cleanup queries (retention)
CREATE INDEX IF NOT EXISTS idx_monitor_checks_created_at ON monitor_checks (created_at);
