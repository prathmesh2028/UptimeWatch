-- Create the activity_events table in the uptimewatch schema
SET search_path TO uptimewatch;

CREATE TABLE IF NOT EXISTS activity_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    monitor_id UUID,
    event_type VARCHAR(100) NOT NULL,
    monitor_name_snapshot VARCHAR(255),
    message TEXT NOT NULL,
    metadata JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_activity_events_user_id
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_activity_events_monitor_id
        FOREIGN KEY (monitor_id)
        REFERENCES monitors(id)
        ON DELETE SET NULL
);

-- Create index on user_id for user-specific queries
CREATE INDEX IF NOT EXISTS idx_activity_events_user_id ON activity_events (user_id);

-- Create index on created_at for sorting (latest first)
CREATE INDEX IF NOT EXISTS idx_activity_events_created_at ON activity_events (created_at DESC);

-- Create composite index on user_id and created_at for efficient recent activity queries
CREATE INDEX IF NOT EXISTS idx_activity_events_user_created ON activity_events (user_id, created_at DESC);

-- Create index on event_type for filtering
CREATE INDEX IF NOT EXISTS idx_activity_events_event_type ON activity_events (event_type);

-- Create index on monitor_id for monitor-specific activity queries
CREATE INDEX IF NOT EXISTS idx_activity_events_monitor_id ON activity_events (monitor_id);
