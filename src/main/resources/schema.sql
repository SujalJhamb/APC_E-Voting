-- This file will be automatically run by Spring Boot on startup

-- Create the Candidates table
CREATE TABLE candidates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    vote_count INT DEFAULT 0
);

-- Create the Voters table
CREATE TABLE voters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    has_voted BOOLEAN DEFAULT FALSE
);
