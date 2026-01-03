CREATE DATABASE IF NOT EXISTS erp;
USE erp;

CREATE TABLE IF NOT EXISTS students(
  user_id INT PRIMARY KEY,
  roll_no VARCHAR(50) UNIQUE,
  program VARCHAR(100),
  year INT
);

CREATE TABLE IF NOT EXISTS instructors(
  user_id INT PRIMARY KEY,
  department VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS courses(
  course_id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) UNIQUE NOT NULL,
  title VARCHAR(255) NOT NULL,
  credits INT NOT NULL
);

CREATE TABLE IF NOT EXISTS sections(
  section_id INT AUTO_INCREMENT PRIMARY KEY,
  course_id INT NOT NULL,
  instructor_id INT NULL,
  capacity INT NOT NULL,
  semester VARCHAR(50),
  year INT,
  drop_deadline DATE NULL,
  meetings JSON NULL,
  class_type VARCHAR(50) NULL,
  FOREIGN KEY (course_id) REFERENCES courses(course_id),
  FOREIGN KEY (instructor_id) REFERENCES instructors(user_id)
);


CREATE TABLE IF NOT EXISTS enrollments(
  enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  section_id INT NOT NULL,
  status ENUM('ENROLLED','DROPPED') DEFAULT 'ENROLLED',
  enrolled_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (student_id, section_id),
  FOREIGN KEY (student_id) REFERENCES students(user_id),
  FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

CREATE TABLE IF NOT EXISTS section_grading_components(
  section_id INT NOT NULL,
  component VARCHAR(100) NOT NULL,
  weight DECIMAL(7,2) NOT NULL,
  PRIMARY KEY (section_id, component),
  FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE
);


CREATE TABLE IF NOT EXISTS grades(
  grade_id INT AUTO_INCREMENT PRIMARY KEY,
  enrollment_id INT NOT NULL,
  component VARCHAR(100) NOT NULL,
  score DECIMAL(7,2) NOT NULL,
  FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS final_grades(
  final_id INT AUTO_INCREMENT PRIMARY KEY,
  enrollment_id INT UNIQUE NOT NULL,
  final_score DECIMAL(7,2),
  letter_grade VARCHAR(4),
  computed_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS attendance(
  attendance_id INT AUTO_INCREMENT PRIMARY KEY,
  enrollment_id INT NOT NULL,
  date DATE NOT NULL,
  status ENUM('PRESENT', 'ABSENT', 'LATE') DEFAULT 'PRESENT',
  FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE,
  UNIQUE(enrollment_id, date)
);

CREATE TABLE IF NOT EXISTS settings(
  `key` VARCHAR(100) PRIMARY KEY,
  `value` VARCHAR(255)
);

INSERT INTO settings (`key`,`value`) VALUES ('maintenance','false')
  ON DUPLICATE KEY UPDATE `value`=`value`;
