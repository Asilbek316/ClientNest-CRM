-- ClientNest CRM - application database user. Run once as root (before or after schema.sql):
--   mysql -u root -p < sql/create_user.sql
-- The program connects with this user (see db.properties), not with root.
CREATE USER IF NOT EXISTS 'crm'@'localhost' IDENTIFIED BY 'crm12345';
CREATE USER IF NOT EXISTS 'crm'@'127.0.0.1' IDENTIFIED BY 'crm12345';
GRANT ALL PRIVILEGES ON clientnest_crm.* TO 'crm'@'localhost';
GRANT ALL PRIVILEGES ON clientnest_crm.* TO 'crm'@'127.0.0.1';
FLUSH PRIVILEGES;
