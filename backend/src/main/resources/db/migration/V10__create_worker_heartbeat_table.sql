-- Create the worker_heartbeat table in the uptimewatch schema
SET search_path TO uptimewatch;

CREATE TABLE IF NOT EXISTS worker_heartbeat (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    worker_id VARCHAR(255) NOT NULL,
    instance_id VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'STARTING',
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_heartbeat_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_poll_at TIMESTAMPTZ,
    last_claimed_at TIMESTAMPTZ,
    last_check_completed_at TIMESTAMPTZ,
    total_checks_completed BIGINT DEFAULT 0,
    total_checks_failed BIGINT DEFAULT 0,
    enabled_monitors_count INTEGER DEFAULT 0,
    due_monitors_count INTEGER DEFAULT 0,
    leased_monitors_count INTEGER DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Create unique constraint on worker_id
CREATE UNIQUE INDEX IF NOT EXISTS idx_worker_heartbeat_worker_id ON worker_heartbeat (worker_id);

-- Create index on status for filtering
CREATE INDEX IF NOT EXISTS idx_worker_heartbeat_status ON worker_heartbeat (status);

-- Create index on last_heartbeat_at for stale worker detection
CREATE INDEX IF NOT EXISTS idx_worker_heartbeat_last_heartbeat ON worker_heartbeat (last_heartbeat_at);

-- Add check constraint for status values
ALTER TABLE worker_heartbeat
ADD CONSTRAINT chk_worker_status_values CHECK (status IN ('STARTING', 'RUNNING', 'DEGRADED', 'STOPPING', 'STOPPED'));

-- Add trigger to automatically update updated_at
CREATE TRIGGER update_worker_heartbeat_updated_at
    BEFORE UPDATE ON worker_heartbeat
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
