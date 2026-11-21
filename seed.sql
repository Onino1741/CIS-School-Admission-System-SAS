USE cis_sas;

INSERT INTO programmes (code, name, description) VALUES
  ('DSE', 'Hong Kong Diploma of Secondary Education', 'CIS DSE secondary programme.'),
  ('IB', 'International Baccalaureate', 'CIS IB secondary programme.');

INSERT INTO programme_places (programme_id, level, capacity, deadline)
SELECT p.id, lvl.level, lvl.capacity, lvl.deadline
FROM programmes p
JOIN (
  SELECT 'DSE' AS code, 'S1' AS level, 2 AS capacity, '2026-12-31' AS deadline
  UNION ALL SELECT 'DSE', 'S2', 30, '2026-11-01'
  UNION ALL SELECT 'DSE', 'S3', 30, '2026-12-31'
  UNION ALL SELECT 'DSE', 'S4', 30, '2026-12-31'
  UNION ALL SELECT 'DSE', 'S5', 30, '2026-12-31'
  UNION ALL SELECT 'DSE', 'S6', 30, '2026-12-31'
  UNION ALL SELECT 'IB', 'S1', 20, '2026-12-31'
  UNION ALL SELECT 'IB', 'S2', 20, '2026-12-31'
  UNION ALL SELECT 'IB', 'S3', 20, '2026-12-31'
  UNION ALL SELECT 'IB', 'S4', 20, '2026-12-31'
  UNION ALL SELECT 'IB', 'S5', 20, '2026-12-31'
  UNION ALL SELECT 'IB', 'S6', 20, '2026-12-31'
) AS lvl ON lvl.code = p.code;

-- Do not insert a fake admin password hash here.
-- Start the Spring Boot app once; DataSeeder creates:
--   email: admin@cis.edu.hk
--   password: Admin#12345
