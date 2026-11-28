-- Test korisnici za automatske testove. Pokrenuti POSLE database/schema.sql iz aplikacije.
-- Lozinka za oba naloga: Test1234!
USE magacin;

INSERT IGNORE INTO korisnici (username, lozinka_hash, uloga) VALUES
  ('test_admin',      '$2y$10$Infvg8mdpd5rL/QPMVrCwOdBPwbuYEE8jOTdgLBrspTG/ANmoPcgC', 'admin'),
  ('test_magacioner', '$2y$10$7OQA5OO6gL8kkKWfqjDFY.cQI00M9AXNkUiX7QDwy4Vlh2xEdrVl2', 'magacioner');
