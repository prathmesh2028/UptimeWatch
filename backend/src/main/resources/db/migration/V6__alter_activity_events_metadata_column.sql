-- Change metadata column from jsonb to text for compatibility with Hibernate String mapping
SET search_path TO uptimewatch;

-- Alter the metadata column type from jsonb to text
ALTER TABLE activity_events ALTER COLUMN metadata TYPE TEXT;
