CREATE TABLE IF NOT EXISTS schema_migrations (
    version VARCHAR(40) NOT NULL PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

DELIMITER //
DROP PROCEDURE IF EXISTS apply_zamsdb_v9_account_active_status//
CREATE PROCEDURE apply_zamsdb_v9_account_active_status()
BEGIN
    DECLARE migration_exists INT DEFAULT 0;

    SELECT COUNT(*) INTO migration_exists
    FROM schema_migrations
    WHERE version = '9.0.0';

    IF migration_exists = 0 THEN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'users'
              AND column_name = 'active_status'
        ) THEN
            ALTER TABLE users
                ADD COLUMN active_status TINYINT NOT NULL DEFAULT 0
                COMMENT '1=active, 0=inactive';
        END IF;

        UPDATE users
        SET active_status =
            CASE WHEN account_status = 'APPROVED' THEN 1 ELSE 0 END;

        INSERT INTO schema_migrations (version, description)
        VALUES ('9.0.0',
                'Add numeric account active_status where 1=active and 0=inactive');
    END IF;
END//
DELIMITER ;

CALL apply_zamsdb_v9_account_active_status();
DROP PROCEDURE apply_zamsdb_v9_account_active_status;

-- SAFE ROLLBACK (after a database backup):
-- ALTER TABLE users DROP COLUMN active_status;
-- DELETE FROM schema_migrations WHERE version = '9.0.0';
