-- Local sample data. Seed accounts have randomly generated passwords.
START TRANSACTION;

INSERT INTO users (id, email, password_hash, role) VALUES
    (1, 'sample-student@example.test', '$2b$10$JqgvoG./VODLZ9svO0RZX.UAe7Tor.Lsi0kZfscytM2BFTQx5V4Gu', 'STUDENT'),
    (2, 'sample-organizer@example.test', '$2b$10$dfYx9sDHoJQqaFPaW7g8i.7XqBaLJZWT7pICXgMMqTxQb9p9NSf56', 'ORGANIZER');

INSERT INTO events (id, name, description, event_date, event_time, location, category) VALUES
    (1, 'Campus Tech Meetup', 'Meet other students interested in technology and software development.',
     '2026-12-15', '14:00:00', 'CPAN 204', 'Technology'),
    (2, 'Winter Career Fair', 'Connect with employers and explore career opportunities.',
     '2027-01-12', '10:00:00', 'Campus Conference Hall', 'Career');

INSERT INTO registrations (user_id, event_id) VALUES (1, 1);

COMMIT;
