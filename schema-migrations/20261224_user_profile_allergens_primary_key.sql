-- Migrates the legacy Hibernate ElementCollection table to a keyed relational table.
-- Neither user_profile_allergens nor user_profile_allergens_legacy is dropped or truncated.
-- Apply explicitly; this migration is not managed by Hibernate ddl-auto.

DROP PROCEDURE IF EXISTS migrate_user_profile_allergens_20261224;

DELIMITER //

CREATE PROCEDURE migrate_user_profile_allergens_20261224()
BEGIN
    DECLARE v_target_exists INT DEFAULT 0;
    DECLARE v_legacy_exists INT DEFAULT 0;
    DECLARE v_column_count INT DEFAULT 0;
    DECLARE v_pk_count INT DEFAULT 0;
    DECLARE v_pk_id_count INT DEFAULT 0;
    DECLARE v_unique_count INT DEFAULT 0;
    DECLARE v_fk_count INT DEFAULT 0;
    DECLARE v_fk_cascade_count INT DEFAULT 0;
    DECLARE v_engine VARCHAR(64);
    DECLARE v_index_count INT DEFAULT 0;
    DECLARE v_constraint_name_conflicts INT DEFAULT 0;
    DECLARE v_message VARCHAR(1000);

    SELECT COUNT(*) INTO v_target_exists
    FROM information_schema.tables
    WHERE table_schema = DATABASE()
      AND table_name = 'user_profile_allergens';

    SELECT COUNT(*) INTO v_legacy_exists
    FROM information_schema.tables
    WHERE table_schema = DATABASE()
      AND table_name = 'user_profile_allergens_legacy';

    IF v_target_exists = 1 THEN
        SELECT COUNT(*) INTO v_pk_count
        FROM information_schema.table_constraints
        WHERE table_schema = DATABASE()
          AND table_name = 'user_profile_allergens'
          AND constraint_type = 'PRIMARY KEY';

        IF v_pk_count > 0 THEN
            SELECT COUNT(*) INTO v_column_count
            FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'user_profile_allergens';

            IF v_column_count <> 3
               OR NOT EXISTS (
                    SELECT 1
                    FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name = 'id'
                      AND data_type = 'bigint'
                      AND is_nullable = 'NO'
                      AND extra = 'auto_increment'
               )
               OR NOT EXISTS (
                    SELECT 1
                    FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name = 'user_profile_id'
                      AND data_type = 'bigint'
                      AND is_nullable = 'NO'
               )
               OR NOT EXISTS (
                    SELECT 1
                    FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name = 'allergen'
                      AND data_type = 'varchar'
                      AND character_maximum_length = 255
                      AND is_nullable = 'NO'
               )
               OR EXISTS (
                    SELECT 1
                    FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name NOT IN ('id', 'user_profile_id', 'allergen')
               ) THEN
                SET v_message = 'Migration 20261224: unexpected schema for user_profile_allergens.';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT COUNT(*) INTO v_pk_count
            FROM information_schema.key_column_usage
            WHERE constraint_schema = DATABASE()
              AND table_name = 'user_profile_allergens'
              AND constraint_name = 'PRIMARY';

            SELECT COUNT(*) INTO v_pk_id_count
            FROM information_schema.key_column_usage
            WHERE constraint_schema = DATABASE()
              AND table_name = 'user_profile_allergens'
              AND constraint_name = 'PRIMARY'
              AND column_name = 'id';

            IF v_pk_count <> 1 OR v_pk_id_count <> 1 THEN
                SET v_message = 'Migration 20261224: unexpected primary key; expected PRIMARY KEY (id).';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT engine INTO v_engine
            FROM information_schema.tables
            WHERE table_schema = DATABASE()
              AND table_name = 'user_profile_allergens';

            IF v_engine IS NULL OR UPPER(v_engine) <> 'INNODB' THEN
                SET v_message = 'Migration 20261224: user_profile_allergens must use InnoDB.';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT COUNT(*) INTO v_unique_count
            FROM information_schema.table_constraints tc
            WHERE tc.constraint_schema = DATABASE()
              AND tc.table_name = 'user_profile_allergens'
              AND tc.constraint_type = 'UNIQUE'
              AND (
                    SELECT COUNT(*)
                    FROM information_schema.key_column_usage k
                    WHERE k.constraint_schema = tc.constraint_schema
                      AND k.table_name = tc.table_name
                      AND k.constraint_name = tc.constraint_name
                      AND k.column_name IN ('user_profile_id', 'allergen')
              ) = 2
              AND (
                    SELECT COUNT(*)
                    FROM information_schema.key_column_usage k
                    WHERE k.constraint_schema = tc.constraint_schema
                      AND k.table_name = tc.table_name
                      AND k.constraint_name = tc.constraint_name
              ) = 2;

            IF v_unique_count = 0 THEN
                SET v_message = 'Migration 20261224: missing UNIQUE (user_profile_id, allergen).';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT COUNT(*) INTO v_fk_count
            FROM information_schema.key_column_usage
            WHERE constraint_schema = DATABASE()
              AND table_name = 'user_profile_allergens'
              AND referenced_table_schema = DATABASE()
              AND column_name = 'user_profile_id'
              AND referenced_table_name = 'user_profiles'
              AND referenced_column_name = 'id';

            IF v_fk_count <> 1 THEN
                SET v_message = 'Migration 20261224: missing FK user_profile_id -> user_profiles(id).';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT COUNT(*) INTO v_fk_cascade_count
            FROM information_schema.referential_constraints rc
            JOIN information_schema.key_column_usage kcu
              ON kcu.constraint_schema = rc.constraint_schema
             AND kcu.constraint_name = rc.constraint_name
             AND kcu.table_name = rc.table_name
            WHERE rc.constraint_schema = DATABASE()
              AND rc.table_name = 'user_profile_allergens'
              AND rc.delete_rule = 'CASCADE'
              AND kcu.referenced_table_schema = DATABASE()
              AND kcu.column_name = 'user_profile_id'
              AND kcu.referenced_table_name = 'user_profiles'
              AND kcu.referenced_column_name = 'id';

            IF v_fk_cascade_count <> 1 THEN
                SET v_message = 'Migration 20261224: FK delete rule must be CASCADE.';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT COUNT(*) INTO v_index_count
            FROM information_schema.statistics
            WHERE table_schema = DATABASE()
              AND table_name = 'user_profile_allergens'
              AND (
                    (index_name = 'uk_user_profile_allergen'
                     AND non_unique = 0
                     AND seq_in_index = 1
                     AND column_name = 'user_profile_id')
                 OR (index_name = 'uk_user_profile_allergen'
                     AND non_unique = 0
                     AND seq_in_index = 2
                     AND column_name = 'allergen')
                    OR (index_name = 'idx_user_profile_allergen_profile'
                     AND non_unique = 1
                     AND seq_in_index = 1
                     AND column_name = 'user_profile_id')
              );

            IF v_index_count <> 3
               OR (
                    SELECT COUNT(*)
                    FROM information_schema.statistics
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND index_name = 'uk_user_profile_allergen'
               ) <> 2
               OR (
                    SELECT COUNT(*)
                    FROM information_schema.statistics
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND index_name = 'idx_user_profile_allergen_profile'
               ) <> 1 THEN
                SET v_message = 'Migration 20261224: expected indexes are missing or structurally incorrect.';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;
        ELSE
            IF v_legacy_exists = 1 THEN
                SET v_message = 'Migration 20261224: inconsistent state; target lacks PK and legacy exists.';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            SELECT COUNT(*) INTO v_column_count
            FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'user_profile_allergens';

            IF v_column_count <> 2
               OR NOT EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name = 'user_profile_id'
                      AND data_type = 'bigint'
               )
               OR NOT EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name = 'allergen'
                      AND data_type = 'varchar'
                      AND character_maximum_length = 255
               )
               OR EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_schema = DATABASE()
                      AND table_name = 'user_profile_allergens'
                      AND column_name NOT IN ('user_profile_id', 'allergen')
               ) THEN
                SET v_message = 'Migration 20261224: unexpected legacy schema for user_profile_allergens.';
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
            END IF;

            RENAME TABLE user_profile_allergens TO user_profile_allergens_legacy;
            SET v_target_exists = 0;
            SET v_legacy_exists = 1;
        END IF;
    END IF;

    IF v_legacy_exists = 1 THEN
        SELECT COUNT(*) INTO v_column_count
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = 'user_profile_allergens_legacy';

        IF v_column_count <> 2
           OR NOT EXISTS (
                SELECT 1 FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profile_allergens_legacy'
                  AND column_name = 'user_profile_id'
                  AND data_type = 'bigint'
           )
           OR NOT EXISTS (
                SELECT 1 FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profile_allergens_legacy'
                  AND column_name = 'allergen'
                  AND data_type = 'varchar'
                  AND character_maximum_length = 255
           )
           OR EXISTS (
                SELECT 1 FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profile_allergens_legacy'
                  AND column_name NOT IN ('user_profile_id', 'allergen')
           )
           OR EXISTS (
                SELECT 1 FROM information_schema.table_constraints
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profile_allergens_legacy'
                  AND constraint_type = 'PRIMARY KEY'
           ) THEN
            SET v_message = 'Migration 20261224: unexpected schema for user_profile_allergens_legacy.';
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
        END IF;

        IF EXISTS (
             SELECT 1
             FROM user_profile_allergens_legacy legacy
             LEFT JOIN user_profiles profile ON profile.id = legacy.user_profile_id
             WHERE legacy.user_profile_id IS NULL
                OR legacy.allergen IS NULL
                OR TRIM(legacy.allergen) = ''
                OR profile.id IS NULL
        ) THEN
             SET v_message = 'Migration 20261224: legacy has NULL, blank, or orphan allergen rows.';
             SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
        END IF;
    END IF;

    IF v_target_exists = 0 THEN
        SELECT COUNT(*) INTO v_constraint_name_conflicts
        FROM (
            SELECT constraint_name
            FROM information_schema.table_constraints
            WHERE constraint_schema = DATABASE()
              AND constraint_name IN ('uk_user_profile_allergen', 'fk_user_profile_allergen_profile')
            UNION ALL
            SELECT constraint_name
            FROM information_schema.referential_constraints
            WHERE constraint_schema = DATABASE()
              AND constraint_name IN ('uk_user_profile_allergen', 'fk_user_profile_allergen_profile')
        ) conflicts;

        IF v_constraint_name_conflicts > 0 THEN
            SET v_message = 'Migration 20261224: constraint naming conflict.';
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_message;
        END IF;

        CREATE TABLE user_profile_allergens (
            id BIGINT NOT NULL AUTO_INCREMENT,
            user_profile_id BIGINT NOT NULL,
            allergen VARCHAR(255) NOT NULL,
            PRIMARY KEY (id),
            CONSTRAINT uk_user_profile_allergen UNIQUE (user_profile_id, allergen),
            INDEX idx_user_profile_allergen_profile (user_profile_id),
            CONSTRAINT fk_user_profile_allergen_profile
                FOREIGN KEY (user_profile_id) REFERENCES user_profiles (id)
                ON DELETE CASCADE
        ) ENGINE=InnoDB;

        SET v_target_exists = 1;
    END IF;

    IF v_legacy_exists = 1 THEN
        INSERT INTO user_profile_allergens (user_profile_id, allergen)
        SELECT DISTINCT legacy.user_profile_id, legacy.allergen
        FROM user_profile_allergens_legacy legacy
        INNER JOIN user_profiles profile ON profile.id = legacy.user_profile_id
        WHERE legacy.user_profile_id IS NOT NULL
          AND legacy.allergen IS NOT NULL
          AND TRIM(legacy.allergen) <> ''
          AND NOT EXISTS (
              SELECT 1
              FROM user_profile_allergens target
              WHERE target.user_profile_id = legacy.user_profile_id
                AND target.allergen = legacy.allergen
          );
    END IF;
END //

DELIMITER ;

CALL migrate_user_profile_allergens_20261224();

DROP PROCEDURE migrate_user_profile_allergens_20261224;
