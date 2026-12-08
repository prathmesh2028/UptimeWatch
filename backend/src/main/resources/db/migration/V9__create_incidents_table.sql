-- Create the incidents table in the uptimewatch schema
SET search_path TO uptimewatch;

CREATE TABLE IF NOT EXISTS incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    monitor_id UUID NOT NULL,
    user_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    resolved_at TIMESTAMPTZ,
    duration_ms BIGINT,
    reason VARCHAR(255),
    last_error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_incidents_monitor_id
        FOREIGN KEY (monitor_id)
        REFERENCES monitors(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_incidents_user_id
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_incidents_status CHECK (status IN ('OPEN', 'RESOLVED'))
);

-- Create partial unique index to ensure one monitor cannot have multiple simultaneously open incidents
CREATE UNIQUE INDEX IF NOT EXISTS idx_incidents_monitor_open
ON incidents (monitor_id)
WHERE status = 'OPEN';

-- Create index on monitor_id for monitor-specific queries
CREATE INDEX IF NOT EXISTS idx_incidents_monitor_id ON incidents (monitor_id);

-- Create index on user_id for user-specific queries
CREATE INDEX IF NOT EXISTS idx_incidents_user_id ON incidents (user_id);

-- Create index on status for filtering
CREATE INDEX IF NOT EXISTS idx_incidents_status ON incidents (status);

-- Create index on started_at for sorting (newest first)
CREATE INDEX IF NOT EXISTS idx_incidents_started_at ON incidents (started_at DESC);

-- Create composite index on user_id and status for efficient user incident queries
CREATE INDEX IF NOT EXISTS idx_incidents_user_status ON incidents (user_id, status);

-- Create composite index on monitor_id and started_at for monitor incident history
CREATE INDEX IF NOT EXISTS idx_incidents_monitor_started ON incidents (monitor_id, started_at DESC);

-- Add a trigger to automatically update updated_at
CREATE TRIGGER update_incidents_updated_at
    BEFORE UPDATE ON incidents
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
