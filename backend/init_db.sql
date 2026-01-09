DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS teachers;

CREATE TABLE teachers (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL
);

CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    roll_no TEXT UNIQUE NOT NULL,
    class_name TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    teacher_id INTEGER REFERENCES teachers(id) ON DELETE SET NULL
);

CREATE TABLE attendance (
    id SERIAL PRIMARY KEY,
    student_id INTEGER REFERENCES students(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    status TEXT NOT NULL, 
    UNIQUE(student_id, date) 
);

INSERT INTO teachers (name, email, password_hash) VALUES
('Prof. Snape', 'sn@gmail.com', 'pro123');

INSERT INTO students (name, roll_no, class_name, password_hash, teacher_id) VALUES
('Harry Potter', 'A01', 'Gryffindor', 'stu123', 1),
('Hermione Granger', 'A02', 'Gryffindor', 'stu123', 1),
('Ron Weasley', 'A03', 'Gryffindor', 'stu123', 1),
('Draco Malfoy', 'S01', 'Slytherin', 'stu123', 1),
('Pansy Parkinson', 'S02', 'Slytherin', 'stu123', 1);
