CREATE TABLE IF NOT EXISTS schema_migrations (
    version VARCHAR(40) NOT NULL PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

DELIMITER //
DROP PROCEDURE IF EXISTS apply_zamsdb_v7_rbac//
CREATE PROCEDURE apply_zamsdb_v7_rbac()
BEGIN
    DECLARE migration_exists INT DEFAULT 0;

    SELECT COUNT(*) INTO migration_exists
    FROM schema_migrations
    WHERE version = '7.0.0';

    IF migration_exists = 0 THEN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND column_name = 'role'
        ) THEN
            ALTER TABLE users
                ADD COLUMN role ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF';
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND column_name = 'account_status'
        ) THEN
            ALTER TABLE users
                ADD COLUMN account_status ENUM('PENDING', 'APPROVED', 'REJECTED', 'DISABLED')
                NOT NULL DEFAULT 'PENDING';
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND column_name = 'status_changed_by'
        ) THEN
            ALTER TABLE users ADD COLUMN status_changed_by INT NULL;
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND column_name = 'status_changed_at'
        ) THEN
            ALTER TABLE users ADD COLUMN status_changed_at TIMESTAMP NULL DEFAULT NULL;
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND column_name = 'updated_at'
        ) THEN
            ALTER TABLE users
                ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                ON UPDATE CURRENT_TIMESTAMP;
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND index_name = 'idx_users_role_status'
        ) THEN
            CREATE INDEX idx_users_role_status ON users (role, account_status);
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.table_constraints
            WHERE constraint_schema = DATABASE()
              AND table_name = 'users'
              AND constraint_name = 'fk_users_status_changed_by'
              AND constraint_type = 'FOREIGN KEY'
        ) THEN
            ALTER TABLE users
                ADD CONSTRAINT fk_users_status_changed_by
                FOREIGN KEY (status_changed_by) REFERENCES users (id)
                ON DELETE SET NULL ON UPDATE CASCADE;
        END IF;

        UPDATE users SET role = 'STAFF', account_status = 'APPROVED';

        INSERT INTO schema_migrations (version, description)
        VALUES ('7.0.0', 'Add account roles, approval status, and approval audit fields');
    END IF;
END//
DELIMITER ;

CALL apply_zamsdb_v7_rbac();
DROP PROCEDURE apply_zamsdb_v7_rbac;
