-- Learning Sessions Table
CREATE TABLE IF NOT EXISTS learning_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    module_name VARCHAR(255),
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP,
    duration_minutes INTEGER,
    completion_status VARCHAR(50),
    score INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_learning_sessions_student ON learning_sessions(student_id, started_at DESC);

-- Error Tracking Table
CREATE TABLE IF NOT EXISTS error_tracking (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_id UUID REFERENCES learning_sessions(id) ON DELETE SET NULL,
    error_type VARCHAR(50),
    context VARCHAR(500),
    user_input VARCHAR(100),
    expected_input VARCHAR(100),
    occurred_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_error_tracking_student ON error_tracking(student_id, occurred_at DESC);
CREATE INDEX idx_error_tracking_type ON error_tracking(error_type);

-- Comments
COMMENT ON TABLE learning_sessions IS 'Tracks individual learning sessions';
COMMENT ON TABLE error_tracking IS 'Detailed tracking of errors made during learning sessions';
