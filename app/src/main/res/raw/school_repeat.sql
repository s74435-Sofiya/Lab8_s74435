-- Create courses table;
CREATE TABLE IF NOT EXISTS courses (
    code TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    credit INTEGER
);

-- Insert course data;
INSERT OR REPLACE INTO courses VALUES ('MOB101', 'Mobile Programming', 3);

INSERT OR REPLACE INTO courses VALUES ('WEB101', 'Web Programming', 3);
INSERT OR REPLACE INTO courses VALUES ('PRJ401', 'Final Year Project', 6);