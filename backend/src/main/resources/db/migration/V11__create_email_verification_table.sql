-- Create the email_verification table for secure email change verification
SET search_path TO uptimewatch;

CREATE TABLE IF NOT EXISTS email_verification (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    new_email VARCHAR(255) NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_email_verification_user_id
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- Create unique index on user_id to prevent multiple pending email changes
CREATE UNIQUE INDEX IF NOT EXISTS idx_email_verification_user_id ON email_verification (user_id) WHERE consumed_at IS NULL;

-- Create index on token_hash for fast token lookup
CREATE INDEX IF NOT EXISTS idx_email_verification_token_hash ON email_verification (token_hash);

-- Create index on expires_at for cleanup of expired tokens
CREATE INDEX IF NOT EXISTS idx_email_verification_expires_at ON email_verification (expires_at);

-- Create index on new_email for duplicate email checking during verification
CREATE INDEX IF NOT EXISTS idx_email_verification_new_email ON email_verification (new_email) WHERE consumed_at IS NULL;

-- Add a comment to document the table purpose
COMMENT ON TABLE email_verification IS 'Stores pending email change requests with secure token hashes';
