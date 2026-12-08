-- Create the monitors table in the uptimewatch schema
SET search_path TO uptimewatch;

CREATE TABLE IF NOT EXISTS monitors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    url TEXT NOT NULL,
    normalized_url TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'NOT_CHECKED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_monitors_user_id
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- Create a composite unique constraint on user_id and normalized_url
CREATE UNIQUE INDEX IF NOT EXISTS idx_monitors_user_url ON monitors (user_id, normalized_url);

-- Create index on user_id for user-specific queries
CREATE INDEX IF NOT EXISTS idx_monitors_user_id ON monitors (user_id);

-- Create index on status for filtering
CREATE INDEX IF NOT EXISTS idx_monitors_status ON monitors (status);

-- Create index on created_at for sorting
CREATE INDEX IF NOT EXISTS idx_monitors_created_at ON monitors (created_at DESC);

-- Add a trigger to automatically update updated_at
CREATE TRIGGER update_monitors_updated_at
    BEFORE UPDATE ON monitors
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
