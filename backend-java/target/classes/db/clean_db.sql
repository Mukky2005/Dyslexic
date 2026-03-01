-- Clean Database Script
-- Deletes all data to ensure clean state for testing

-- Disable constraints temporarily to ensure deletion (Postgres specific)
-- SET session_replication_role = 'replica';

-- Delete in correct dependency order
DELETE FROM teacher_notes;
DELETE FROM parent_feedback;
DELETE FROM progress_trends;
DELETE FROM assessment_results;
DELETE FROM assigned_activities;
DELETE FROM activity_library;

-- Delete profiles
DELETE FROM parent_profiles;
DELETE FROM student_profiles;
DELETE FROM teacher_profiles;

-- Delete core tables
DELETE FROM users;
DELETE FROM organizations;

-- Reset constraints
-- SET session_replication_role = 'origin';

SELECT 'Database cleaned successfully' as status;
