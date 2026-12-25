USE evoting;

INSERT INTO candidates (name, party)
VALUES
    ('Aarav Sharma', 'Student Progress Party'),
    ('Isha Patel', 'Campus Reform Group'),
    ('Kabir Singh', 'Independent Students Union');

INSERT INTO voters (full_name, email, password_hash)
VALUES
    ('Ananya Verma', 'ananya.verma@example.com', '$2a$12$dummy-hash-for-seed-voter-ananya'),
    ('Rohan Mehta', 'rohan.mehta@example.com', '$2a$12$dummy-hash-for-seed-voter-rohan');
