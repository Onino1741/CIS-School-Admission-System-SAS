-- CIS SAS schema (aligned with Functional Spec + Spring Boot backend)
CREATE DATABASE IF NOT EXISTS cis_sas
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cis_sas;

CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  hkid VARCHAR(20) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_hkid (hkid),
  UNIQUE KEY uk_users_email (email)
);

CREATE TABLE verification_codes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code CHAR(6) NOT NULL,
  purpose ENUM('REGISTER', 'LOGIN', 'RESET') NOT NULL,
  expires_at DATETIME NOT NULL,
  used BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (id),
  CONSTRAINT fk_codes_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE programmes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(10) NOT NULL,
  name VARCHAR(100) NOT NULL,
  description TEXT,
  PRIMARY KEY (id),
  UNIQUE KEY uk_programmes_code (code)
);

CREATE TABLE programme_places (
  id BIGINT NOT NULL AUTO_INCREMENT,
  programme_id BIGINT NOT NULL,
  level ENUM('S1', 'S2', 'S3', 'S4', 'S5', 'S6') NOT NULL,
  capacity INT NOT NULL,
  deadline DATE NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_place_level (programme_id, level),
  CONSTRAINT fk_place_programme FOREIGN KEY (programme_id) REFERENCES programmes (id),
  CONSTRAINT chk_capacity CHECK (capacity >= 0)
);

CREATE TABLE applications (
  id BIGINT NOT NULL AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  programme_place_id BIGINT NOT NULL,
  status ENUM('SUCCESS', 'FAIL', 'WAIT') NULL,
  offer_status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'EXPIRED') NOT NULL DEFAULT 'PENDING',
  submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  decided_at DATETIME NULL,
  released BOOLEAN NOT NULL DEFAULT FALSE,
  released_at DATETIME NULL,
  offer_reply_deadline DATE NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_student_place (student_id, programme_place_id),
  CONSTRAINT fk_application_student FOREIGN KEY (student_id) REFERENCES users (id),
  CONSTRAINT fk_application_place FOREIGN KEY (programme_place_id) REFERENCES programme_places (id)
);

CREATE TABLE email_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  application_id BIGINT NULL,
  type ENUM('OTP', 'APPLICATION_ACK', 'RESULT', 'REMINDER', 'STATUS_CHANGE') NOT NULL,
  subject VARCHAR(200) NULL,
  body TEXT NULL,
  delivery ENUM('SMTP', 'LOCAL') NULL,
  sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_email_user FOREIGN KEY (user_id) REFERENCES users (id),
  CONSTRAINT fk_email_application FOREIGN KEY (application_id) REFERENCES applications (id)
);

CREATE TABLE audit_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  application_id BIGINT NOT NULL,
  admin_id BIGINT NOT NULL,
  action ENUM('APPROVE', 'REJECT', 'WAIT', 'REASSIGN') NOT NULL,
  remark VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_audit_application FOREIGN KEY (application_id) REFERENCES applications (id),
  CONSTRAINT fk_audit_admin FOREIGN KEY (admin_id) REFERENCES users (id)
);

CREATE INDEX idx_app_status ON applications (status);
CREATE INDEX idx_app_place ON applications (programme_place_id);
CREATE INDEX idx_vc_user ON verification_codes (user_id);
