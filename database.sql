-- MySQL Database Script for Classroom Poll & Quiz Arena
-- Database Name: classroom_poll_db

CREATE DATABASE IF NOT EXISTS classroom_poll_db;
USE classroom_poll_db;

-- Table 1: Stores poll/quiz questions
CREATE TABLE IF NOT EXISTS polls (
    id INT PRIMARY KEY AUTO_INCREMENT,
    question VARCHAR(255) NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    is_quiz BOOLEAN NOT NULL DEFAULT FALSE,
    is_open BOOLEAN NOT NULL DEFAULT TRUE
);

-- Table 2: Stores answer options and vote counts for each poll
CREATE TABLE IF NOT EXISTS poll_options (
    id INT PRIMARY KEY AUTO_INCREMENT,
    poll_id INT NOT NULL,
    option_text VARCHAR(200) NOT NULL,
    votes INT NOT NULL DEFAULT 0,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_poll FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE
);

-- Sample Records (Inserted automatically by the app if tables are empty)
INSERT INTO polls (id, question, created_by, is_quiz, is_open) VALUES
(1, 'Which Java topic took the longest to understand?', 'Group Demo', FALSE, TRUE),
(2, 'Quick Quiz: Which Spring annotation marks the Data Access (DAO) layer?', 'Group Demo', TRUE, TRUE),
(3, 'Best snack during late-night coding and exam prep?', 'Group Demo', FALSE, TRUE);

INSERT INTO poll_options (poll_id, option_text, votes, is_correct) VALUES
(1, 'Spring Boot & Dependency Injection', 5, FALSE),
(1, 'JDBC & SQL Joins', 4, FALSE),
(1, 'Multithreading & Synchronization', 3, FALSE),
(1, 'Collections & Generics', 2, FALSE),

(2, '@Repository', 6, TRUE),
(2, '@Controller', 1, FALSE),
(2, '@RequestMapping', 2, FALSE),
(2, '@ResponseBody', 0, FALSE),

(3, 'Masala Chai & Samosa', 7, FALSE),
(3, 'Cold Coffee', 4, FALSE),
(3, 'Maggi', 5, FALSE),
(3, 'Pizza', 2, FALSE);
