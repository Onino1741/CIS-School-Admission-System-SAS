USE cis_sas;
INSERT INTO users (name, hkid, phone, email, password_hash, role, email_verified)
VALUES ('SAS Administrator','A0000000','90000000','admin@cis.edu.hk',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoO.5.tZ5d2Xj6rC1x6fO8V1s4w2H1G3K2','ADMIN',TRUE);
INSERT INTO programmes (code, name, description) VALUES
('DSE','Hong Kong Diploma of Secondary Education','DSE programme offered by CIS'),
('IB','International Baccalaureate','IB programme offered by CIS');

INSERT INTO programme_places (programme_id, level, capacity, deadline) VALUES
(1,'S1',170,'2026-12-15'),(1,'S2',170,'2026-12-15'),(1,'S3',170,'2026-12-15'),
(1,'S4',170,'2026-12-15'),(1,'S5',170,'2026-12-15'),(1,'S6',170,'2026-12-15');

INSERT INTO programme_places (programme_id, level, capacity, deadline) VALUES
(2,'S1',170,'2026-12-15'),(2,'S2',170,'2026-12-15'),(2,'S3',170,'2026-12-15'),
(2,'S4',170,'2026-12-15'),(2,'S5',170,'2026-12-15'),(2,'S6',170,'2026-12-15');