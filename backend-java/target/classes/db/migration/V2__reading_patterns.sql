-- Additional tables for Reading Pattern Tracking and Weekly Summaries

-- Reading Patterns Table
CREATE TABLE IF NOT EXISTS reading_patterns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content_text TEXT NOT NULL,
    difficulty_level VARCHAR(20),
    language VARCHAR(10),
    ai_suggested BOOLEAN DEFAULT TRUE,
    expected_duration INTEGER,
    word_count INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_reading_patterns_student ON reading_patterns(student_id);
CREATE INDEX idx_reading_patterns_difficulty ON reading_patterns(difficulty_level, language, is_active);

-- Reading Attempts Table
CREATE TABLE IF NOT EXISTS reading_attempts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reading_pattern_id UUID NOT NULL REFERENCES reading_patterns(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    spoken_text TEXT,
    accuracy_score DECIMAL(5,2),
    match_percentage DECIMAL(5,2),
    duration_seconds INTEGER,
    is_passed BOOLEAN DEFAULT FALSE,
    mistakes_count INTEGER DEFAULT 0,
    audio_file_path VARCHAR(500),
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reading_attempts_student ON reading_attempts(student_id, attempted_at DESC);
CREATE INDEX idx_reading_attempts_pattern ON reading_attempts(reading_pattern_id);

-- Reading Mistakes Table
CREATE TABLE IF NOT EXISTS reading_mistakes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reading_attempt_id UUID NOT NULL REFERENCES reading_attempts(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expected_word VARCHAR(100),
    spoken_word VARCHAR(100),
    mistake_type VARCHAR(50),
    word_position INTEGER,
    occurrence_count INTEGER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved BOOLEAN DEFAULT FALSE
);

CREATE INDEX idx_reading_mistakes_student ON reading_mistakes(student_id, created_at);
CREATE INDEX idx_reading_mistakes_type ON reading_mistakes(mistake_type);
CREATE INDEX idx_reading_mistakes_attempt ON reading_mistakes(reading_attempt_id);

-- Weekly Summaries Table
CREATE TABLE IF NOT EXISTS weekly_summaries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    week_start_date DATE NOT NULL,
    week_end_date DATE NOT NULL,
    total_reading_sessions INTEGER DEFAULT 0,
    total_mistakes INTEGER DEFAULT 0,
    average_accuracy DOUBLE PRECISION,
    total_time_spent INTEGER,
    words_read INTEGER DEFAULT 0,
    mistake_breakdown JSONB,
    common_mistakes JSONB,
    improvement_percentage DOUBLE PRECISION,
    strengths TEXT,
    areas_for_improvement TEXT,
    recommendations TEXT,
    pdf_file_path VARCHAR(500),
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generated_by UUID,
    UNIQUE(student_id, week_start_date)
);

CREATE INDEX idx_weekly_summaries_student ON weekly_summaries(student_id, week_start_date DESC);
CREATE INDEX idx_weekly_summaries_date_range ON weekly_summaries(week_start_date, week_end_date);

-- Comments
COMMENT ON TABLE reading_patterns IS 'AI-suggested reading content for students';
COMMENT ON TABLE reading_attempts IS 'Student attempts at reading patterns with speech-to-text comparison';
COMMENT ON TABLE reading_mistakes IS 'Individual mistakes made during reading attempts';
COMMENT ON TABLE weekly_summaries IS 'Comprehensive weekly progress reports for parents and teachers';
