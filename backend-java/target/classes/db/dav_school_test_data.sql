-- DAV School Test Data (Fixed UUIDs)
-- Password for all users: "Sri@123"

-- Clear data
DELETE FROM teacher_notes;
DELETE FROM parent_feedback;
DELETE FROM progress_trends;
DELETE FROM assessment_results;
DELETE FROM assigned_activities;
DELETE FROM activity_library;
DELETE FROM student_profiles;
DELETE FROM parent_profiles;
DELETE FROM teacher_profiles;
DELETE FROM users;
DELETE FROM organizations;

-- ============================================
-- ORGANIZATION: DAV School (ID: 1111...)
-- ============================================
INSERT INTO organizations (id, name, type, district, state, official_email, contact_person_name, phone, status, max_teachers, current_teachers_count, created_at, updated_at, approval_date)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'DAV School', 'SCHOOL', 'Chennai', 'Tamil Nadu', 'admin@davschool.edu', 'Principal Sharma', '9876543210', 'ACTIVE', 20, 4, NOW(), NOW(), NOW());

-- ============================================
-- USERS - TEACHERS (ID: 2222...)
-- ============================================
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    ('22222222-2222-2222-2222-222222222201', 'teacher1@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Teacher 1', '9876543221', true, NOW(), NOW()),
    ('22222222-2222-2222-2222-222222222202', 'teacher2@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Teacher 2', '9876543222', true, NOW(), NOW()),
    ('22222222-2222-2222-2222-222222222203', 'teacher3@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Teacher 3', '9876543223', true, NOW(), NOW()),
    ('22222222-2222-2222-2222-222222222204', 'teacher4@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'Teacher 4', '9876543224', true, NOW(), NOW());

-- ============================================
-- TEACHER PROFILES (ID: 2222... but starting with A)
-- ============================================
INSERT INTO teacher_profiles (id, user_id, organization_id, status, student_count, max_students, created_at, updated_at)
VALUES
    ('22222222-aaaa-2222-2222-222222222201', '22222222-2222-2222-2222-222222222201', '11111111-1111-1111-1111-111111111111', 'ACTIVE', 3, 15, NOW(), NOW()),
    ('22222222-aaaa-2222-2222-222222222202', '22222222-2222-2222-2222-222222222202', '11111111-1111-1111-1111-111111111111', 'ACTIVE', 3, 15, NOW(), NOW()),
    ('22222222-aaaa-2222-2222-222222222203', '22222222-2222-2222-2222-222222222203', '11111111-1111-1111-1111-111111111111', 'ACTIVE', 3, 15, NOW(), NOW()),
    ('22222222-aaaa-2222-2222-222222222204', '22222222-2222-2222-2222-222222222204', '11111111-1111-1111-1111-111111111111', 'ACTIVE', 3, 15, NOW(), NOW());

-- ============================================
-- USERS - STUDENTS (ID: 3333...)
-- ============================================
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    -- Teacher 1's students (01-03)
    ('33333333-3333-3333-3333-333333333301', 'student1@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 1', '9876543301', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333302', 'student2@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 2', '9876543302', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333303', 'student3@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 3', '9876543303', true, NOW(), NOW()),
    
    -- Teacher 2's students (04-06)
    ('33333333-3333-3333-3333-333333333304', 'student4@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 4', '9876543304', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333305', 'student5@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 5', '9876543305', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333306', 'student6@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 6', '9876543306', true, NOW(), NOW()),
    
    -- Teacher 3's students (07-09)
    ('33333333-3333-3333-3333-333333333307', 'student7@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 7', '9876543307', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333308', 'student8@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 8', '9876543308', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333309', 'student9@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 9', '9876543309', true, NOW(), NOW()),
    
    -- Teacher 4's students (10-12)
    ('33333333-3333-3333-3333-333333333310', 'student10@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 10', '9876543310', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333311', 'student11@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 11', '9876543311', true, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333312', 'student12@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'Student 12', '9876543312', true, NOW(), NOW());

-- ============================================
-- STUDENT PROFILES (ID: 3333... starting with A)
-- ============================================
INSERT INTO student_profiles (id, user_id, teacher_id, age, student_id_string, dyslexia_level, dyslexia_severity_score, learning_weeks, consecutive_learning_days, created_at, updated_at)
VALUES
    -- Teacher 1
    ('33333333-aaaa-3333-3333-333333333301', '33333333-3333-3333-3333-333333333301', '22222222-aaaa-2222-2222-222222222201', 10, 'DAV-STU-001', 'MODERATE', 65.5, 4, 12, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333302', '33333333-3333-3333-3333-333333333302', '22222222-aaaa-2222-2222-222222222201', 9, 'DAV-STU-002', 'MILD', 35.2, 6, 18, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333303', '33333333-3333-3333-3333-333333333303', '22222222-aaaa-2222-2222-222222222201', 11, 'DAV-STU-003', 'SEVERE', 82.7, 2, 5, NOW(), NOW()),
    
    -- Teacher 2
    ('33333333-aaaa-3333-3333-333333333304', '33333333-3333-3333-3333-333333333304', '22222222-aaaa-2222-2222-222222222202', 8, 'DAV-STU-004', 'MILD', 28.9, 8, 25, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333305', '33333333-3333-3333-3333-333333333305', '22222222-aaaa-2222-2222-222222222202', 10, 'DAV-STU-005', 'MODERATE', 55.3, 5, 15, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333306', '33333333-3333-3333-3333-333333333306', '22222222-aaaa-2222-2222-222222222202', 9, 'DAV-STU-006', 'MILD', 32.1, 7, 20, NOW(), NOW()),
    
    -- Teacher 3
    ('33333333-aaaa-3333-3333-333333333307', '33333333-3333-3333-3333-333333333307', '22222222-aaaa-2222-2222-222222222203', 11, 'DAV-STU-007', 'MODERATE', 68.4, 3, 9, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333308', '33333333-3333-3333-3333-333333333308', '22222222-aaaa-2222-2222-222222222203', 10, 'DAV-STU-008', 'SEVERE', 88.2, 1, 3, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333309', '33333333-3333-3333-3333-333333333309', '22222222-aaaa-2222-2222-222222222203', 8, 'DAV-STU-009', 'MILD', 25.6, 9, 28, NOW(), NOW()),
    
    -- Teacher 4
    ('33333333-aaaa-3333-3333-333333333310', '33333333-3333-3333-3333-333333333310', '22222222-aaaa-2222-2222-222222222204', 9, 'DAV-STU-010', 'MODERATE', 58.7, 4, 11, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333311', '33333333-3333-3333-3333-333333333311', '22222222-aaaa-2222-2222-222222222204', 10, 'DAV-STU-011', 'MILD', 42.3, 5, 14, NOW(), NOW()),
    ('33333333-aaaa-3333-3333-333333333312', '33333333-3333-3333-3333-333333333312', '22222222-aaaa-2222-2222-222222222204', 11, 'DAV-STU-012', 'MODERATE', 61.8, 3, 8, NOW(), NOW());

-- ============================================
-- USERS - PARENTS (ID: 4444...)
-- ============================================
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    ('44444444-4444-4444-4444-444444444401', 'parent1@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 1', '9876544001', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444402', 'parent2@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 2', '9876544002', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444403', 'parent3@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 3', '9876544003', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444404', 'parent4@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 4', '9876544004', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444405', 'parent5@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 5', '9876544005', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444406', 'parent6@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 6', '9876544006', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444407', 'parent7@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 7', '9876544007', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444408', 'parent8@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 8', '9876544008', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444409', 'parent9@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 9', '9876544009', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444410', 'parent10@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 10', '9876544010', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444411', 'parent11@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 11', '9876544011', true, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444412', 'parent12@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'Parent 12', '9876544012', true, NOW(), NOW());

-- ============================================
-- PARENT PROFILES (ID: 4444... starting with A)
-- ============================================
INSERT INTO parent_profiles (id, user_id, student_id, relationship, created_at, updated_at)
VALUES
    ('44444444-aaaa-4444-4444-444444444401', '44444444-4444-4444-4444-444444444401', '33333333-aaaa-3333-3333-333333333301', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444402', '44444444-4444-4444-4444-444444444402', '33333333-aaaa-3333-3333-333333333302', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444403', '44444444-4444-4444-4444-444444444403', '33333333-aaaa-3333-3333-333333333303', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444404', '44444444-4444-4444-4444-444444444404', '33333333-aaaa-3333-3333-333333333304', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444405', '44444444-4444-4444-4444-444444444405', '33333333-aaaa-3333-3333-333333333305', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444406', '44444444-4444-4444-4444-444444444406', '33333333-aaaa-3333-3333-333333333306', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444407', '44444444-4444-4444-4444-444444444407', '33333333-aaaa-3333-3333-333333333307', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444408', '44444444-4444-4444-4444-444444444408', '33333333-aaaa-3333-3333-333333333308', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444409', '44444444-4444-4444-4444-444444444409', '33333333-aaaa-3333-3333-333333333309', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444410', '44444444-4444-4444-4444-444444444410', '33333333-aaaa-3333-3333-333333333310', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444411', '44444444-4444-4444-4444-444444444411', '33333333-aaaa-3333-3333-333333333311', 'PARENT', NOW(), NOW()),
    ('44444444-aaaa-4444-4444-444444444412', '44444444-4444-4444-4444-444444444412', '33333333-aaaa-3333-3333-333333333312', 'PARENT', NOW(), NOW());

-- ============================================
-- PROGRESS TRENDS (Sample data)
-- ============================================
INSERT INTO progress_trends (id, student_id, week_number, phonetic_score, visual_score, memory_score, overall_progress, ai_status, created_at)
VALUES
    (gen_random_uuid(), '33333333-aaaa-3333-3333-333333333301', 4, 70.0, 75.0, 68.0, 71.0, 'GREEN', NOW() - INTERVAL '7 days'),
    (gen_random_uuid(), '33333333-aaaa-3333-3333-333333333303', 2, 35.0, 36.0, 32.0, 34.3, 'RED', NOW() - INTERVAL '7 days'),
    (gen_random_uuid(), '33333333-aaaa-3333-3333-333333333308', 1, 28.0, 30.0, 26.0, 28.0, 'RED', NOW() - INTERVAL '7 days');

-- Display summary
SELECT 'DAV School test data inserted successfully!' as status;
