CREATE TABLE IF NOT EXISTS lecturers (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS courses (
    code TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    credit INTEGER,
    lecturer_id INTEGER,
    FOREIGN KEY (lecturer_id) REFERENCES lecturers(id)
);

INSERT OR REPLACE INTO lecturers VALUES (1, 'Dr. Ahmad');
INSERT OR REPLACE INTO lecturers VALUES (2, 'Dr. Sarah');

INSERT OR REPLACE INTO courses VALUES ('MOB101', 'Mobile Programming', 3, 1);
INSERT OR REPLACE INTO courses VALUES ('WEB101', 'Web Programming', 3, 2);
INSERT OR REPLACE INTO courses VALUES ('PRJ401', 'Final Year Project', 6, 1);