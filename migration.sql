-- Migration script to unify tags
-- Run this script in your MySQL database

-- Disable safe update mode to allow full table updates
SET SQL_SAFE_UPDATES = 0;

-- 1. Add new tags column to post table
-- Check if column exists logic is not easily doable in pure SQL without procedures, 
-- but assuming this is a one-time migration on the current schema:
ALTER TABLE post ADD COLUMN tags JSON COMMENT 'Unified tags';

-- 2. Migrate existing tags to the new column
-- Merge role_tags, series_tags, and style_tags into one JSON array
UPDATE post 
SET tags = JSON_MERGE_PRESERVE(
    COALESCE(role_tags, '[]'), 
    COALESCE(series_tags, '[]'), 
    COALESCE(style_tags, '[]')
);

-- 3. Drop old columns
ALTER TABLE post DROP COLUMN role_tags;
ALTER TABLE post DROP COLUMN series_tags;
ALTER TABLE post DROP COLUMN style_tags;

-- Re-enable safe update mode
SET SQL_SAFE_UPDATES = 1;

-- 4. Update tag table (Optional: remove type distinction)
-- We will ignore the 'type' column in the application code, 
-- but you can also set all types to 'general' if you want to clean up the DB.
-- SET SQL_SAFE_UPDATES = 0;
-- UPDATE tag SET type = 'general';
-- SET SQL_SAFE_UPDATES = 1;
