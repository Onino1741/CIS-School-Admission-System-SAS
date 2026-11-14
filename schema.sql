DROP DATABASE IF EXISTS cis_sas;
CREATE DATABASE cis_sas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cis_sas;

CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  hkid VARCHAR(20) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('STUDENT','ADMIN') NOT NULL DEFAULT 'STUDENT',
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE verification_codes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  code CHAR(6) NOT NULL,
  purpose ENUM('REGISTER','LOGIN','RESET') NOT NULL,
  expires_at DATETIME NOT NULL,
  used BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_vc_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE programmes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(10) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  description TEXT
) ENGINE=InnoDB;

CREATE TABLE programme_places (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  programme_id BIGINT NOT NULL,
  level ENUM('S1','S2','S3','S4','S5','S6') NOT NULL,
  capacity INT NOT NULL,
  deadline DATE NOT NULL,
  CONSTRAINT chk_capacity CHECK (capacity >= 0),
  CONSTRAINT uq_prog_level UNIQUE (programme_id, level),
  CONSTRAINT fk_pp_prog FOREIGN KEY (programme_id) REFERENCES programmes(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE applications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id BIGINT NOT NULL,
  programme_place_id BIGINT NOT NULL,
  status ENUM('WAIT','SUCCESS','FAIL') NOT NULL DEFAULT 'WAIT',
  offer_status ENUM('PENDING','ACCEPTED','REJECTED') NOT NULL DEFAULT 'PENDING',
  submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  decided_at DATETIME NULL,
  CONSTRAINT uq_student_place UNIQUE (student_id, programme_place_id),
  CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_app_place FOREIGN KEY (programme_place_id) REFERENCES programme_places(id)
) ENGINE=InnoDB;

CREATE TABLE email_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  application_id BIGINT NULL,
  type ENUM('APPLICATION_ACK','RESULT','STATUS_CHANGE') NOT NULL,
  sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_em_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_em_app FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE audit_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  application_id BIGINT NOT NULL,
  admin_id BIGINT NOT NULL,
  action ENUM('APPROVE','REJECT','WAIT','REASSIGN') NOT NULL,
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_au_app FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
  CONSTRAINT fk_au_admin FOREIGN KEY (admin_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE INDEX idx_app_status ON applications(status);
CREATE INDEX idx_app_place ON applications(programme_place_id);
CREATE INDEX idx_vc_user ON verification_codes(user_id);