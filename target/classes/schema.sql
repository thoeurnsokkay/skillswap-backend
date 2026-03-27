-- ==========================================
-- Skill-Swap Hub Database Schema
-- PostgreSQL
-- ==========================================

-- Drop existing tables (safe re-run)
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS messages CASCADE;
DROP TABLE IF EXISTS matches CASCADE;
DROP TABLE IF EXISTS skills CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- ==========================================
-- USERS TABLE
-- ==========================================
CREATE TABLE users (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(120) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20) DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    bio         TEXT,
    avatar_url  VARCHAR(255),
    location    VARCHAR(100),
    is_active   BOOLEAN DEFAULT TRUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================
-- SKILLS TABLE
-- ==========================================
CREATE TABLE skills (
    id          SERIAL PRIMARY KEY,
    user_id     INT NOT NULL,
    skill_name  VARCHAR(100) NOT NULL,
    category    VARCHAR(50),
    type        VARCHAR(20) CHECK (type IN ('OFFERED', 'WANTED')),
    level       VARCHAR(20) CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'EXPERT')),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_skill_user
        FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ==========================================
-- MATCHES TABLE
-- ==========================================
CREATE TABLE matches (
    id          SERIAL PRIMARY KEY,
    user1_id    INT NOT NULL,
    user2_id    INT NOT NULL,
    skill1_id   INT,           -- skill user1 offers
    skill2_id   INT,           -- skill user2 offers
    status      VARCHAR(20) DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_match_user1
        FOREIGN KEY(user1_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_user2
        FOREIGN KEY(user2_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_skill1
        FOREIGN KEY(skill1_id) REFERENCES skills(id) ON DELETE SET NULL,
    CONSTRAINT fk_match_skill2
        FOREIGN KEY(skill2_id) REFERENCES skills(id) ON DELETE SET NULL
);

-- ==========================================
-- MESSAGES TABLE
-- ==========================================
CREATE TABLE messages (
    id          SERIAL PRIMARY KEY,
    match_id    INT NOT NULL,
    sender_id   INT NOT NULL,
    content     TEXT NOT NULL,
    is_read     BOOLEAN DEFAULT FALSE,
    sent_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_msg_match
        FOREIGN KEY(match_id) REFERENCES matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_sender
        FOREIGN KEY(sender_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ==========================================
-- REVIEWS TABLE
-- ==========================================
CREATE TABLE reviews (
    id           SERIAL PRIMARY KEY,
    reviewer_id  INT NOT NULL,
    reviewee_id  INT NOT NULL,
    match_id     INT,
    rating       INT CHECK (rating BETWEEN 1 AND 5),
    comment      TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reviewer
        FOREIGN KEY(reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviewee
        FOREIGN KEY(reviewee_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_match
        FOREIGN KEY(match_id) REFERENCES matches(id) ON DELETE SET NULL,

    -- Prevent duplicate reviews per match
    CONSTRAINT unique_review_per_match
        UNIQUE (reviewer_id, reviewee_id, match_id)
);

-- ==========================================
-- INDEXES
-- ==========================================
CREATE INDEX idx_skills_user_id   ON skills(user_id);
CREATE INDEX idx_skills_type      ON skills(type);
CREATE INDEX idx_matches_user1    ON matches(user1_id);
CREATE INDEX idx_matches_user2    ON matches(user2_id);
CREATE INDEX idx_matches_status   ON matches(status);
CREATE INDEX idx_messages_match   ON messages(match_id);
CREATE INDEX idx_reviews_reviewee ON reviews(reviewee_id);

-- ==========================================
-- SAMPLE DATA
-- ==========================================

-- Users (passwords are bcrypt of "password123")
INSERT INTO users (name, email, password, role, bio, location) VALUES
('Alice Chen',    'alice@email.com',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER',  'Python developer who loves teaching.', 'Phnom Penh'),
('Bob Smith',     'bob@email.com',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER',  'Chemistry teacher, learning to code.', 'Siem Reap'),
('Charlie Kim',   'charlie@email.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER',  'Musician and guitarist.', 'Battambang'),
('Admin User',    'admin@email.com',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'Platform administrator.', 'Phnom Penh');

-- Update admin user
UPDATE users 
SET role = 'ADMIN' 
WHERE email = 'admin@gmail.com';

-- Skills
INSERT INTO skills (user_id, skill_name, category, type, level) VALUES
(1, 'Python',       'Technology', 'OFFERED',  'EXPERT'),
(1, 'Chemistry',    'Science',    'WANTED',   'BEGINNER'),
(2, 'Chemistry',    'Science',    'OFFERED',  'EXPERT'),
(2, 'Python',       'Technology', 'WANTED',   'BEGINNER'),
(3, 'Guitar',       'Music',      'OFFERED',  'INTERMEDIATE'),
(3, 'Photography',  'Art',        'WANTED',   'BEGINNER');

-- Match (Alice <-> Bob: Python for Chemistry)
INSERT INTO matches (user1_id, user2_id, skill1_id, skill2_id, status) VALUES
(1, 2, 1, 3, 'ACCEPTED');

-- Messages
INSERT INTO messages (match_id, sender_id, content) VALUES
(1, 1, 'Hi Bob! I can teach you Python, would you teach me Chemistry?'),
(1, 2, 'Absolutely! That sounds like a great swap. When are you free?'),
(1, 1, 'I am free on weekends. How about Saturday morning?');

-- Reviews
INSERT INTO reviews (reviewer_id, reviewee_id, match_id, rating, comment) VALUES
(1, 2, 1, 5, 'Bob is an amazing Chemistry teacher! Very patient and clear.'),
(2, 1, 1, 5, 'Alice explained Python perfectly. Highly recommend!');

-- ==========================================
-- USEFUL QUERIES
-- ==========================================

-- Find all skills per user
-- SELECT u.name, s.skill_name, s.type, s.level
-- FROM users u JOIN skills s ON u.id = s.user_id;

-- Find possible mutual matches (matching algorithm)
-- SELECT u1.name AS learner, u2.name AS teacher, s1.skill_name AS wanted_skill
-- FROM skills s1
-- JOIN skills s2 ON LOWER(s1.skill_name) = LOWER(s2.skill_name)
-- JOIN users u1 ON s1.user_id = u1.id
-- JOIN users u2 ON s2.user_id = u2.id
-- WHERE s1.type = 'WANTED' AND s2.type = 'OFFERED' AND u1.id != u2.id;
