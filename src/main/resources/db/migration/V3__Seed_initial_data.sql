-- Flyway migration: Seed initial demo data
-- Interview concept #4 (Profiles) + #10 (Flyway-based data migration)
-- This migration runs for all profiles including dev; Flyway's default behavior skips seed
-- migrations if any rows exist (idempotent via row count checks in the application layer).

-- Insert demo authors
INSERT INTO authors (name, country) VALUES ('J.K. Rowling', 'UK');
INSERT INTO authors (name, country) VALUES ('George R.R. Martin', 'USA');

-- Insert demo books (both with the same genre "Fantasy", simulating Flyweight reuse)
INSERT INTO books (title, genre, price, author_id) 
  VALUES ('Harry Potter and the Philosopher''s Stone', 'Fantasy', 19.99, 1);
INSERT INTO books (title, genre, price, author_id) 
  VALUES ('A Game of Thrones', 'Fantasy', 24.50, 2);
