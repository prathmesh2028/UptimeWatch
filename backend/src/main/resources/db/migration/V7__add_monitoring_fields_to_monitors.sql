-- Add monitoring fields to monitors table
SET search_path TO uptimewatch;

-- Add new monitoring columns to monitors table
ALTER TABLE monitors
ADD COLUMN IF NOT EXISTS enabled BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS check_interval_seconds INTEGER DEFAULT 300,
ADD COLUMN IF NOT EXISTS timeout_seconds INTEGER DEFAULT 10,
ADD COLUMN IF NOT EXISTS expected_status_min INTEGER DEFAULT 200,
ADD COLUMN IF NOT EXISTS expected_status_max INTEGER DEFAULT 399,
ADD COLUMN IF NOT EXISTS last_checked_at TIMESTAMPTZ,
ADD COLUMN IF NOT EXISTS next_check_at TIMESTAMPTZ,
ADD COLUMN IF NOT EXISTS last_success_at TIMESTAMPTZ,
ADD COLUMN IF NOT EXISTS last_response_time_ms BIGINT,
ADD COLUMN IF NOT EXISTS consecutive_failures INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS consecutive_successes INTEGER DEFAULT 0,
ADD COLUMN IF NOT EXISTS first_failure_at TIMESTAMPTZ,
ADD COLUMN IF NOT EXISTS check_lease_token UUID,
ADD COLUMN IF NOT EXISTS check_lease_until TIMESTAMPTZ;

-- Update existing monitors with NOT_CHECKED status to PENDING
UPDATE monitors
SET status = 'PENDING'
WHERE status = 'NOT_CHECKED';

-- Set next_check_at for monitors that don't have it yet (for existing monitors)
UPDATE monitors
SET next_check_at = NOW()
WHERE next_check_at IS NULL AND enabled = TRUE;

-- Create index on enabled for filtering enabled monitors
CREATE INDEX IF NOT EXISTS idx_monitors_enabled ON monitors (enabled);

-- Create index on next_check_at for scheduling queries
CREATE INDEX IF NOT EXISTS idx_monitors_next_check_at ON monitors (next_check_at);

-- Create composite index on enabled and next_check_at for efficient due monitor queries
CREATE INDEX IF NOT EXISTS idx_monitors_enabled_next_check ON monitors (enabled, next_check_at);

-- Create index on check_lease_until for lease expiration queries
CREATE INDEX IF NOT EXISTS idx_monitors_check_lease_until ON monitors (check_lease_until);

-- Add check constraint for check_interval_seconds (min 60 seconds)
ALTER TABLE monitors
ADD CONSTRAINT chk_check_interval_min CHECK (check_interval_seconds >= 60);

-- Add check constraint for timeout_seconds (max 30 seconds, must be less than interval)
ALTER TABLE monitors
ADD CONSTRAINT chk_timeout_max CHECK (timeout_seconds <= 30);

-- Add check constraint for timeout_seconds (must be less than check_interval_seconds)
ALTER TABLE monitors
ADD CONSTRAINT chk_timeout_less_than_interval CHECK (timeout_seconds < check_interval_seconds);

-- Add check constraint for expected_status_range
ALTER TABLE monitors
ADD CONSTRAINT chk_expected_status_range CHECK (expected_status_min <= expected_status_max);

-- Add check constraint for status values
ALTER TABLE monitors
ADD CONSTRAINT chk_status_values CHECK (status IN ('PENDING', 'UP', 'DOWN', 'PAUSED'));
