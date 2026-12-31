-- The default only fills rows that already exist, then it is removed.
ALTER TABLE submissions ADD COLUMN source_code TEXT NOT NULL DEFAULT '';
ALTER TABLE submissions ALTER COLUMN source_code DROP DEFAULT;
