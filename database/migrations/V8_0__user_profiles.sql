CREATE TABLE IF NOT EXISTS schema_migrations (
    version VARCHAR(40) NOT NULL PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

DELIMITER //
DROP PROCEDURE IF EXISTS apply_zamsdb_v8_user_profiles//
CREATE PROCEDURE apply_zamsdb_v8_user_profiles()
BEGIN
    DECLARE migration_exists INT DEFAULT 0;

    SELECT COUNT(*) INTO migration_exists
    FROM schema_migrations
    WHERE version = '8.0.0';

    IF migration_exists = 0 THEN
        CREATE TABLE IF NOT EXISTS user_profiles (
            id INT NOT NULL AUTO_INCREMENT,
            user_id INT NOT NULL,
            first_name VARCHAR(50) NULL,
            middle_name VARCHAR(50) NULL,
            last_name VARCHAR(50) NULL,
            contact_number VARCHAR(20) NULL,
            email VARCHAR(100) NULL,
            position VARCHAR(100) NULL,
            department VARCHAR(100) NULL,
            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                ON UPDATE CURRENT_TIMESTAMP,
            PRIMARY KEY (id),
            UNIQUE KEY uq_user_profiles_user_id (user_id),
            CONSTRAINT fk_user_profiles_user
                FOREIGN KEY (user_id) REFERENCES users (id)
                ON DELETE CASCADE ON UPDATE CASCADE
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

        INSERT INTO user_profiles (
            user_id, first_name, middle_name, last_name,
            contact_number, email, created_at
        )
        SELECT
            u.id, u.firstname, u.middlename, u.lastname,
            u.mobilenumber, u.email, COALESCE(u.created_at, CURRENT_TIMESTAMP)
        FROM users u
        WHERE NOT EXISTS (
            SELECT 1 FROM user_profiles p WHERE p.user_id = u.id
        )
        AND (
            u.firstname IS NOT NULL OR u.middlename IS NOT NULL
            OR u.lastname IS NOT NULL OR u.mobilenumber IS NOT NULL
            OR u.email IS NOT NULL
        );

        INSERT INTO schema_migrations (version, description)
        VALUES ('8.0.0', 'Create dedicated one-to-one user profile records');
    END IF;
END//
DELIMITER ;

CALL apply_zamsdb_v8_user_profiles();
DROP PROCEDURE apply_zamsdb_v8_user_profiles;

-- SAFE ROLLBACK (execute only after a database backup):
-- DROP TABLE IF EXISTS user_profiles;
-- DELETE FROM schema_migrations WHERE version = '8.0.0';
