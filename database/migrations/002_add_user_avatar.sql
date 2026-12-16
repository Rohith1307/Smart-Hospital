-- Apply once to an existing medicore_db before starting the updated backend.
USE medicore_db;

ALTER TABLE users ADD COLUMN avatar_data_url MEDIUMTEXT NULL AFTER phone;
