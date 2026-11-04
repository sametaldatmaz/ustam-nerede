-- Bu dosyayı db/local-setup.sql olarak kopyalayın, CHANGE_ME yerine
-- config/application.yml içindeki şifreyi yazın ve root ile çalıştırın:
--   mysql -u root -p < db/local-setup.sql
CREATE DATABASE IF NOT EXISTS ustam_nerede CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
CREATE DATABASE IF NOT EXISTS ustam_nerede_test CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
CREATE USER IF NOT EXISTS 'ustam_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
ALTER USER 'ustam_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
GRANT ALL PRIVILEGES ON ustam_nerede.* TO 'ustam_app'@'localhost';
GRANT ALL PRIVILEGES ON ustam_nerede_test.* TO 'ustam_app'@'localhost';
FLUSH PRIVILEGES;
