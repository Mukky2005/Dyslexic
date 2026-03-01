-- DyslexiaLearn Platform - Seed Data
-- This script populates the database with sample data for testing

-- Clear existing data (in reverse order of dependencies)
DELETE FROM teacher_notes;
DELETE FROM parent_feedback;
DELETE FROM progress_trends;
DELETE FROM assessment_results;
DELETE FROM assigned_activities;
DELETE FROM activity_library;
DELETE FROM student_profiles;
DELETE FROM teacher_profiles;
DELETE FROM users;
DELETE FROM organizations;

-- ============================================
-- ORGANIZATIONS
-- ============================================
INSERT INTO organizations (id, name, type, district, state, official_email, contact_person_name, phone, status, max_teachers, current_teachers_count, created_at, updated_at, approval_date)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'Sunrise Public School', 'SCHOOL', 'Chennai', 'Tamil Nadu', 'admin@sunriseschool.edu', 'Dr. Priya Sharma', '9876543210', 'ACTIVE', 15, 2, NOW(), NOW(), NOW()),
    ('22222222-2222-2222-2222-222222222222', 'Hope Learning Center', 'NGO', 'Coimbatore', 'Tamil Nadu', 'contact@hopelearning.org', 'Mr. Rajesh Kumar', '9876543211', 'ACTIVE', 10, 1, NOW(), NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333333', 'Green Valley School', 'SCHOOL', 'Bangalore', 'Karnataka', 'info@greenvalley.edu', 'Ms. Anjali Reddy', '9876543212', 'ACTIVE', 20, 1, NOW(), NOW(), NOW());

-- ============================================
-- USERS (Teachers and Students)
-- ============================================
-- Password for all users: "password123" (BCrypt hash)
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    -- Teachers
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'teacher1@sunriseschool.edu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Mrs. Lakshmi Iyer', '9876543220', true, NOW(), NOW()),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'teacher2@sunriseschool.edu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Mr. Arjun Menon', '9876543221', true, NOW(), NOW()),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'teacher3@hopelearning.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Ms. Divya Nair', '9876543222', true, NOW(), NOW()),
    ('dddddddd-dddd-dddd-dddd-dddddddddddd', 'teacher4@greenvalley.edu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Mr. Karthik Subramanian', '9876543223', true, NOW(), NOW()),
    
    -- Students
    ('10000000-0000-0000-0000-000000000001', 'student1@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Aarav Patel', '9876543301', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000002', 'student2@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Ananya Reddy', '9876543302', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000003', 'student3@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Rohan Sharma', '9876543303', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000004', 'student4@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Diya Kumar', '9876543304', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000005', 'student5@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Arjun Menon', '9876543305', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000006', 'student6@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Ishaan Gupta', '9876543306', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000007', 'student7@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Saanvi Joshi', '9876543307', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000008', 'student8@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Vivaan Singh', '9876543308', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000009', 'student9@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Aanya Desai', '9876543309', true, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000010', 'student10@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Kabir Malhotra', '9876543310', true, NOW(), NOW());

-- ============================================
-- TEACHER PROFILES
-- ============================================
INSERT INTO teacher_profiles (id, user_id, organization_id, status, student_count, max_students, created_at, updated_at)
VALUES
    ('aaaa0000-0000-0000-0000-000000000001', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'ACTIVE', 5, 15, NOW(), NOW()),
    ('bbbb0000-0000-0000-0000-000000000002', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '11111111-1111-1111-1111-111111111111', 'ACTIVE', 3, 15, NOW(), NOW()),
    ('cccc0000-0000-0000-0000-000000000003', 'cccccccc-cccc-cccc-cccc-cccccccccccc', '22222222-2222-2222-2222-222222222222', 'ACTIVE', 2, 10, NOW(), NOW()),
    ('dddd0000-0000-0000-0000-000000000004', 'dddddddd-dddd-dddd-dddd-dddddddddddd', '33333333-3333-3333-3333-333333333333', 'ACTIVE', 0, 20, NOW(), NOW());

-- ============================================
-- STUDENT PROFILES
-- ============================================
INSERT INTO student_profiles (id, user_id, teacher_id, age, student_id_string, dyslexia_level, dyslexia_severity_score, learning_weeks, consecutive_learning_days, created_at, updated_at)
VALUES
    ('20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', 'aaaa0000-0000-0000-0000-000000000001', 10, 'STU001', 'MODERATE', 65.5, 4, 12, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000002', 'aaaa0000-0000-0000-0000-000000000001', 9, 'STU002', 'MILD', 35.2, 6, 18, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000003', 'aaaa0000-0000-0000-0000-000000000001', 11, 'STU003', 'SEVERE', 82.7, 2, 5, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000004', 'aaaa0000-0000-0000-0000-000000000001', 8, 'STU004', 'MILD', 28.9, 8, 25, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000005', 'aaaa0000-0000-0000-0000-000000000001', 10, 'STU005', 'MODERATE', 55.3, 5, 15, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000006', 'bbbb0000-0000-0000-0000-000000000002', 9, 'STU006', 'MILD', 32.1, 7, 20, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000007', 'bbbb0000-0000-0000-0000-000000000002', 11, 'STU007', 'MODERATE', 68.4, 3, 9, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000008', 'bbbb0000-0000-0000-0000-000000000002', 10, 'STU008', 'SEVERE', 88.2, 1, 3, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000009', '10000000-0000-0000-0000-000000000009', 'cccc0000-0000-0000-0000-000000000003', 8, 'STU009', 'MILD', 25.6, 9, 28, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000010', '10000000-0000-0000-0000-000000000010', 'cccc0000-0000-0000-0000-000000000003', 9, 'STU010', 'MODERATE', 58.7, 4, 11, NOW(), NOW());

-- ============================================
-- ASSESSMENT RESULTS
-- ============================================
INSERT INTO assessment_results (id, student_id, assessment_type, score, max_score, time_taken_seconds, difficulty_level, created_at)
VALUES
    -- Student 1 assessments
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 'PHONETIC_AWARENESS', 12, 20, 180, 'MODERATE', NOW() - INTERVAL '20 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 'VISUAL_PROCESSING', 14, 20, 165, 'MODERATE', NOW() - INTERVAL '19 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 'MEMORY_SEQUENCING', 11, 20, 195, 'MODERATE', NOW() - INTERVAL '18 days'),
    
    -- Student 2 assessments
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 'PHONETIC_AWARENESS', 16, 20, 145, 'MILD', NOW() - INTERVAL '25 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 'VISUAL_PROCESSING', 17, 20, 140, 'MILD', NOW() - INTERVAL '24 days'),
    
    -- Student 3 assessments
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 'PHONETIC_AWARENESS', 6, 20, 240, 'SEVERE', NOW() - INTERVAL '10 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 'VISUAL_PROCESSING', 7, 20, 235, 'SEVERE', NOW() - INTERVAL '9 days'),
    
    -- Student 4 assessments
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 'PHONETIC_AWARENESS', 18, 20, 130, 'MILD', NOW() - INTERVAL '30 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 'VISUAL_PROCESSING', 19, 20, 125, 'MILD', NOW() - INTERVAL '29 days');

-- ============================================
-- PROGRESS TRENDS
-- ============================================
INSERT INTO progress_trends (id, student_id, week_number, phonetic_score, visual_score, memory_score, overall_progress, ai_status, created_at)
VALUES
    -- Student 1 progress (MODERATE - showing improvement)
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 1, 55.0, 60.0, 50.0, 55.0, 'YELLOW', NOW() - INTERVAL '28 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 2, 60.0, 65.0, 55.0, 60.0, 'YELLOW', NOW() - INTERVAL '21 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 3, 65.0, 70.0, 62.0, 65.7, 'YELLOW', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 4, 70.0, 75.0, 68.0, 71.0, 'GREEN', NOW() - INTERVAL '7 days'),
    
    -- Student 2 progress (MILD - good progress)
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 1, 75.0, 78.0, 72.0, 75.0, 'GREEN', NOW() - INTERVAL '42 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 2, 78.0, 82.0, 76.0, 78.7, 'GREEN', NOW() - INTERVAL '35 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 3, 82.0, 85.0, 80.0, 82.3, 'GREEN', NOW() - INTERVAL '28 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 4, 85.0, 88.0, 83.0, 85.3, 'GREEN', NOW() - INTERVAL '21 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 5, 87.0, 90.0, 85.0, 87.3, 'GREEN', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 6, 90.0, 92.0, 88.0, 90.0, 'GREEN', NOW() - INTERVAL '7 days'),
    
    -- Student 3 progress (SEVERE - needs attention)
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 1, 30.0, 32.0, 28.0, 30.0, 'RED', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 2, 35.0, 36.0, 32.0, 34.3, 'RED', NOW() - INTERVAL '7 days'),
    
    -- Student 4 progress (MILD - excellent)
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 1, 80.0, 82.0, 78.0, 80.0, 'GREEN', NOW() - INTERVAL '56 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 2, 83.0, 85.0, 81.0, 83.0, 'GREEN', NOW() - INTERVAL '49 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 3, 86.0, 88.0, 84.0, 86.0, 'GREEN', NOW() - INTERVAL '42 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 4, 89.0, 91.0, 87.0, 89.0, 'GREEN', NOW() - INTERVAL '35 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 5, 91.0, 93.0, 89.0, 91.0, 'GREEN', NOW() - INTERVAL '28 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 6, 93.0, 95.0, 91.0, 93.0, 'GREEN', NOW() - INTERVAL '21 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 7, 95.0, 96.0, 93.0, 94.7, 'GREEN', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000004', 8, 96.0, 97.0, 95.0, 96.0, 'GREEN', NOW() - INTERVAL '7 days');

-- ============================================
-- ACTIVITY LIBRARY
-- ============================================
INSERT INTO activity_library (id, activity_type, title, description, difficulty_level, target_skill, estimated_duration_minutes, content_data, is_active, created_at, updated_at)
VALUES
    (gen_random_uuid(), 'PHONETIC_READING', 'Sound Blending Practice', 'Practice blending letter sounds to form words', 'MILD', 'PHONETIC_AWARENESS', 15, '{"words": ["cat", "dog", "sun", "run"]}', true, NOW(), NOW()),
    (gen_random_uuid(), 'VISUAL_WORD_RECOGNITION', 'Sight Words Level 1', 'Recognize common sight words', 'MILD', 'VISUAL_PROCESSING', 10, '{"words": ["the", "and", "is", "to"]}', true, NOW(), NOW()),
    (gen_random_uuid(), 'MEMORY_GAME', 'Sequence Memory', 'Remember and repeat sequences', 'MODERATE', 'MEMORY_SEQUENCING', 12, '{"sequences": [[1,2,3], [2,4,6]]}', true, NOW(), NOW()),
    (gen_random_uuid(), 'PHONETIC_READING', 'Advanced Phonics', 'Complex sound patterns and blending', 'SEVERE', 'PHONETIC_AWARENESS', 20, '{"words": ["straight", "through", "thought"]}', true, NOW(), NOW());

-- ============================================
-- PARENT FEEDBACK
-- ============================================
INSERT INTO parent_feedback (id, student_id, week_number, home_practice_minutes, engagement_level, parent_notes, created_at)
VALUES
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 1, 90, 'MODERATE', 'Aarav is showing interest but gets tired quickly', NOW() - INTERVAL '21 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 2, 105, 'HIGH', 'Much better this week! He enjoys the audio exercises', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 3, 120, 'HIGH', 'Great progress with reading practice', NOW() - INTERVAL '7 days'),
    
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 1, 150, 'HIGH', 'Ananya loves the learning activities!', NOW() - INTERVAL '35 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 2, 160, 'HIGH', 'Consistently practicing every day', NOW() - INTERVAL '28 days'),
    
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 1, 60, 'LOW', 'Rohan finds it challenging, needs more support', NOW() - INTERVAL '7 days');

-- ============================================
-- TEACHER NOTES
-- ============================================
INSERT INTO teacher_notes (id, student_id, teacher_id, week_number, intervention_type, notes, created_at)
VALUES
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 'aaaa0000-0000-0000-0000-000000000001', 2, 'STRATEGY_ADJUSTMENT', 'Increased audio-based exercises, reduced visual load', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 'aaaa0000-0000-0000-0000-000000000001', 3, 'POSITIVE_REINFORCEMENT', 'Excellent improvement in phonetic awareness', NOW() - INTERVAL '7 days'),
    
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 'aaaa0000-0000-0000-0000-000000000001', 1, 'PARENT_COMMUNICATION', 'Discussed additional support strategies with parents', NOW() - INTERVAL '10 days'),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000003', 'aaaa0000-0000-0000-0000-000000000001', 2, 'CURRICULUM_MODIFICATION', 'Simplified activities, added more repetition', NOW() - INTERVAL '3 days');

-- Display summary
SELECT 'Seed data inserted successfully!' as status;
SELECT COUNT(*) as organization_count FROM organizations;
SELECT COUNT(*) as teacher_count FROM teacher_profiles;
SELECT COUNT(*) as student_count FROM student_profiles;
SELECT COUNT(*) as assessment_count FROM assessment_results;
SELECT COUNT(*) as progress_trend_count FROM progress_trends;
