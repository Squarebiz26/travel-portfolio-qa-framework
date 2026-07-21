-- Local dev seed script for the Travel Portfolio QA Automation Framework.
-- Run this once against your local SQL Server / Azure SQL Edge container to
-- create the database, schema, and test users that match config.properties
-- and src/test/resources/testdata/login_data.json out of the box.

IF DB_ID('travel_portfolio') IS NOT NULL
BEGIN
    ALTER DATABASE travel_portfolio SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE travel_portfolio;
END
GO

CREATE DATABASE travel_portfolio;
GO

USE travel_portfolio;
GO

CREATE TABLE users (
    user_id     INT IDENTITY(1,1) PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100),
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME     NOT NULL DEFAULT GETDATE()
);
GO

CREATE TABLE bookings (
    booking_id    INT IDENTITY(1,1) PRIMARY KEY,
    user_id       INT NOT NULL,
    destination   VARCHAR(100),
    booking_date  DATE,
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);
GO

CREATE TABLE payments (
    payment_id    INT IDENTITY(1,1) PRIMARY KEY,
    user_id       INT NOT NULL,
    amount        DECIMAL(10,2),
    payment_date  DATE,
    CONSTRAINT fk_payments_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);
GO

CREATE TABLE reviews (
    review_id  INT IDENTITY(1,1) PRIMARY KEY,
    user_id    INT NOT NULL,
    rating     INT,
    comments   VARCHAR(500),
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);
GO

-- 'standard_user' matches TARGET_USERNAME in UserDataValidationTest and the
-- "valid_standard_user" case in login_data.json.
-- 'problem_user' matches the "valid_problem_user" case -- intentionally
-- has zero rows in every linked table, to show that code path returns
-- empty results cleanly rather than erroring.
INSERT INTO users (username, email, status) VALUES ('standard_user', 'standard_user@example.com', 'ACTIVE');
INSERT INTO users (username, email, status) VALUES ('problem_user', 'problem_user@example.com', 'ACTIVE');
GO

INSERT INTO bookings (user_id, destination, booking_date)
VALUES ((SELECT user_id FROM users WHERE username = 'standard_user'), 'Paris', '2026-08-01');

INSERT INTO payments (user_id, amount, payment_date)
VALUES ((SELECT user_id FROM users WHERE username = 'standard_user'), 450.00, '2026-08-01');

INSERT INTO reviews (user_id, rating, comments)
VALUES ((SELECT user_id FROM users WHERE username = 'standard_user'), 5, 'Great trip!');
GO
