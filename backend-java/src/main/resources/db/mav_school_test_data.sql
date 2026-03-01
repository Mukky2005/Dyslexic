-- MAV School Test Data (Fixed UUIDs)
-- Password for all users: "Sri@123"

-- ============================================
-- ORGANIZATION: MAV School (ID: 5555...)
-- ============================================
INSERT INTO organizations (id, name, type, district, state, official_email, contact_person_name, phone, status, max_teachers, current_teachers_count, created_at, updated_at, approval_date)
VALUES
    ('55555555-5555-5555-5555-555555555551', 'MAV School', 'SCHOOL', 'Mumbai', 'Maharashtra', 'admin@mavschool.edu', 'Principal Kumar', '9876543250', 'ACTIVE', 10, 1, NOW(), NOW(), NOW());

-- ============================================
-- USER - TEACHER2 (ID: 5555...02)
-- ============================================
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    ('55555555-5555-5555-5555-555555555552', 'teacher2@mavschool.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'TEACHER', 'MAV Teacher 2', '9876543252', true, NOW(), NOW());

-- ============================================
-- TEACHER PROFILE (ID: 5555...A2)
-- ============================================
INSERT INTO teacher_profiles (id, user_id, organization_id, status, student_count, max_students, created_at, updated_at)
VALUES
    ('55555555-aaaa-5555-5555-555555555552', '55555555-5555-5555-5555-555555555552', '55555555-5555-5555-5555-555555555551', 'ACTIVE', 3, 15, NOW(), NOW());

-- ============================================
-- USERS - STUDENTS (ID: 6666...)
-- ============================================
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    ('66666666-6666-6666-6666-666666666601', 'mavstudent1@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'MAV Student 1', '9876543401', true, NOW(), NOW()),
    ('66666666-6666-6666-6666-666666666602', 'mavstudent2@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'MAV Student 2', '9876543402', true, NOW(), NOW()),
    ('66666666-6666-6666-6666-666666666603', 'mavstudent3@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT', 'MAV Student 3', '9876543403', true, NOW(), NOW());

-- ============================================
-- STUDENT PROFILES (ID: 6666...A)
-- ============================================
INSERT INTO student_profiles (id, user_id, teacher_id, age, student_id_string, dyslexia_level, dyslexia_severity_score, learning_weeks, consecutive_learning_days, created_at, updated_at)
VALUES
    ('66666666-aaaa-6666-6666-666666666601', '66666666-6666-6666-6666-666666666601', '55555555-aaaa-5555-5555-555555555552', 9, 'MAV-STU-001', 'MILD', 38.5, 5, 16, NOW(), NOW()),
    ('66666666-aaaa-6666-6666-666666666602', '66666666-6666-6666-6666-666666666602', '55555555-aaaa-5555-5555-555555555552', 10, 'MAV-STU-002', 'MODERATE', 62.3, 3, 10, NOW(), NOW()),
    ('66666666-aaaa-6666-6666-666666666603', '66666666-6666-6666-6666-666666666603', '55555555-aaaa-5555-5555-555555555552', 8, 'MAV-STU-003', 'MILD', 41.7, 6, 19, NOW(), NOW());

-- ============================================
-- USERS - PARENTS (ID: 7777...)
-- ============================================
INSERT INTO users (id, email, password_hash, role, name, phone, is_active, created_at, updated_at)
VALUES
    ('77777777-7777-7777-7777-777777777701', 'mavparent1@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'MAV Parent 1', '9876545001', true, NOW(), NOW()),
    ('77777777-7777-7777-7777-777777777702', 'mavparent2@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'MAV Parent 2', '9876545002', true, NOW(), NOW()),
    ('77777777-7777-7777-7777-777777777703', 'mavparent3@gmail.com', '$2a$10$rN9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PARENT', 'MAV Parent 3', '9876545003', true, NOW(), NOW());

-- ============================================
-- PARENT PROFILES (ID: 7777...A)
-- ============================================
INSERT INTO parent_profiles (id, user_id, student_id, relationship, created_at, updated_at)
VALUES
    ('77777777-aaaa-7777-7777-777777777701', '77777777-7777-7777-7777-777777777701', '66666666-aaaa-6666-6666-666666666601', 'PARENT', NOW(), NOW()),
    ('77777777-aaaa-7777-7777-777777777702', '77777777-7777-7777-7777-777777777702', '66666666-aaaa-6666-6666-666666666602', 'PARENT', NOW(), NOW()),
    ('77777777-aaaa-7777-7777-777777777703', '77777777-7777-7777-7777-777777777703', '66666666-aaaa-6666-6666-666666666603', 'PARENT', NOW(), NOW());

-- ============================================
-- PROGRESS TRENDS (Sample data)
-- ============================================
INSERT INTO progress_trends (id, student_id, week_number, phonetic_score, visual_score, memory_score, overall_progress, ai_status, created_at)
VALUES
    (gen_random_uuid(), '66666666-aaaa-6666-6666-666666666601', 5, 83.0, 85.0, 80.0, 82.7, 'GREEN', NOW() - INTERVAL '7 days'),
    (gen_random_uuid(), '66666666-aaaa-6666-6666-666666666602', 3, 60.0, 62.0, 56.0, 59.3, 'YELLOW', NOW() - INTERVAL '7 days'),
    (gen_random_uuid(), '66666666-aaaa-6666-6666-666666666603', 6, 90.0, 92.0, 88.0, 90.0, 'GREEN', NOW() - INTERVAL '7 days');

-- Display summary
SELECT 'MAV School test data inserted successfully!' as status;
