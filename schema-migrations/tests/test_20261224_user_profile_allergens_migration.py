import os
import subprocess
import unittest
import uuid


ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
MIGRATION = os.path.join(ROOT, "20261224_user_profile_allergens_primary_key.sql")


class MigrationTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.user = os.environ.get("DB_USERNAME")
        cls.password = os.environ.get("DB_PASSWORD")
        cls.host = os.environ.get("MIGRATION_TEST_HOST", "localhost")
        cls.port = os.environ.get("MIGRATION_TEST_PORT", "3306")
        if not cls.user or cls.password is None:
            raise unittest.SkipTest("DB_USERNAME and DB_PASSWORD are required")

    def setUp(self):
        self.database = "twiggy_migration_test_" + uuid.uuid4().hex
        self.extra_databases = []
        self.run_mysql(
            "",
            "CREATE DATABASE `" + self.database + "`;",
            database=False,
        )
        self.run_mysql(
            "CREATE TABLE user_profiles ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY"
            ") ENGINE=InnoDB;",
        )
        self.run_mysql("INSERT INTO user_profiles VALUES (1),(2);")

    def tearDown(self):
        self.run_mysql("", "DROP DATABASE `" + self.database + "`", database=False)
        for database in self.extra_databases:
            self.run_mysql("", "DROP DATABASE `" + database + "`", database=False)

    def mysql_env(self):
        env = os.environ.copy()
        env["MYSQL_PWD"] = self.password
        return env

    def run_mysql(self, sql, extra="", database=True):
        command = [
            "mysql",
            "--protocol=TCP",
            "-h",
            self.host,
            "-P",
            self.port,
            "-u",
            self.user,
        ]
        if database:
            command.extend(["--database", self.database])
        if sql:
            return subprocess.run(
                command,
                input=sql,
                text=True,
                capture_output=True,
                env=self.mysql_env(),
            )
        return subprocess.run(
            command,
            input=extra,
            text=True,
            capture_output=True,
            env=self.mysql_env(),
        )

    def execute(self, sql):
        return self.run_mysql(sql)

    def execute_migration(self):
        with open(MIGRATION, "r", encoding="utf-8") as handle:
            return self.run_mysql(handle.read())

    def scalar(self, sql):
        command = [
            "mysql",
            "--protocol=TCP",
            "-h",
            self.host,
            "-P",
            self.port,
            "-u",
            self.user,
            "--database",
            self.database,
            "--batch",
            "--skip-column-names",
            "-e",
            sql,
        ]
        result = subprocess.run(
            command,
            text=True,
            capture_output=True,
            env=self.mysql_env(),
        )
        self.assertEqual(result.returncode, 0, result.stderr)
        return result.stdout.strip()

    def assert_success(self, result):
        self.assertEqual(result.returncode, 0, result.stderr)

    def test_fresh_migration(self):
        result = self.execute_migration()
        self.assert_success(result)
        self.assertEqual(self.scalar("SHOW COLUMNS FROM user_profile_allergens LIKE 'id'"), "id\tbigint\tNO\tPRI\tNULL\tauto_increment")
        self.assertEqual(self.scalar("SELECT COUNT(*) FROM user_profile_allergens"), "0")

        rerun = self.execute_migration()
        self.assert_success(rerun)

    def test_legacy_migration(self):
        self.execute(
            "CREATE TABLE user_profile_allergens_legacy ("
            "user_profile_id BIGINT, allergen VARCHAR(255)"
            ") ENGINE=InnoDB;"
        )
        self.execute("INSERT INTO user_profile_allergens_legacy VALUES (1,'dairy'),(1,'peanut');")
        result = self.execute_migration()
        self.assert_success(result)
        self.assertEqual(
            self.scalar("SELECT COUNT(*) FROM user_profile_allergens"),
            "2",
        )
        rerun = self.execute_migration()
        self.assert_success(rerun)
        self.assertEqual(
            self.scalar("SELECT COUNT(*) FROM user_profile_allergens"),
            "2",
        )

    def test_empty_legacy_table(self):
        self.execute(
            "CREATE TABLE user_profile_allergens_legacy ("
            "user_profile_id BIGINT, allergen VARCHAR(255)"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assert_success(result)
        self.assertEqual(self.scalar("SELECT COUNT(*) FROM user_profile_allergens"), "0")

    def test_duplicate_legacy_rows_are_deduplicated(self):
        self.execute(
            "CREATE TABLE user_profile_allergens_legacy ("
            "user_profile_id BIGINT, allergen VARCHAR(255)"
            ") ENGINE=InnoDB;"
        )
        self.execute(
            "INSERT INTO user_profile_allergens_legacy VALUES "
            "(1,'dairy'),(1,'dairy'),(1,'peanut');"
        )
        result = self.execute_migration()
        self.assert_success(result)
        self.assertEqual(
            self.scalar("SELECT COUNT(*) FROM user_profile_allergens"),
            "2",
        )

    def test_partially_migrated_states_fail_safely(self):
        ddl = self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255)"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("unexpected schema", result.stderr)

        self.execute("DROP TABLE user_profile_allergens")
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "user_profile_id BIGINT, allergen VARCHAR(255)"
            ") ENGINE=InnoDB;"
        )
        self.execute(
            "CREATE TABLE user_profile_allergens_legacy ("
            "user_profile_id BIGINT, allergen VARCHAR(255)"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("inconsistent state", result.stderr)

    def test_primary_key_table_requires_unique_and_foreign_key(self):
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("missing UNIQUE", result.stderr)

        self.execute("DROP TABLE user_profile_allergens")
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen "
            "UNIQUE (user_profile_id, allergen)"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("missing FK", result.stderr)

    def test_constraint_naming_conflict_fails_safely(self):
        self.execute(
            "CREATE TABLE unrelated ("
            "id BIGINT NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen UNIQUE (id)"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("constraint naming conflict", result.stderr)

    def test_incorrect_foreign_key_delete_behavior_fails_safely(self):
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen "
            "UNIQUE (user_profile_id, allergen),"
            "INDEX idx_user_profile_allergen_profile (user_profile_id),"
            "CONSTRAINT fk_user_profile_allergen_profile "
            "FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id)"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("delete rule", result.stderr)

    def test_incorrect_storage_engine_fails_safely(self):
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen "
            "UNIQUE (user_profile_id, allergen),"
            "INDEX idx_user_profile_allergen_profile (user_profile_id),"
            "CONSTRAINT fk_user_profile_allergen_profile "
            "FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id) "
            "ON DELETE CASCADE"
            ") ENGINE=MyISAM DEFAULT CHARSET=latin1;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("InnoDB", result.stderr)

    def test_reversed_unique_index_fails_safely(self):
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen UNIQUE (allergen, user_profile_id),"
            "INDEX idx_user_profile_allergen_profile (user_profile_id),"
            "CONSTRAINT fk_user_profile_allergen_profile "
            "FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id)"
            " ON DELETE CASCADE"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("indexes", result.stderr)

    def test_unique_index_with_extra_column_fails_safely(self):
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen "
            "UNIQUE (user_profile_id, allergen, id),"
            "INDEX idx_user_profile_allergen_profile (user_profile_id),"
            "CONSTRAINT fk_user_profile_allergen_profile "
            "FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id)"
            " ON DELETE CASCADE"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertTrue("indexes" in result.stderr or "UNIQUE" in result.stderr)

    def test_non_unique_replacement_fails_safely(self):
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "INDEX uk_user_profile_allergen (user_profile_id, allergen),"
            "INDEX idx_user_profile_allergen_profile (user_profile_id),"
            "CONSTRAINT fk_user_profile_allergen_profile "
            "FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id)"
            " ON DELETE CASCADE"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertTrue("UNIQUE" in result.stderr or "indexes" in result.stderr)

    def test_foreign_key_wrong_schema_fails_safely(self):
        other_database = "twiggy_migration_ref_" + uuid.uuid4().hex
        self.extra_databases.append(other_database)
        self.run_mysql(
            "",
            "CREATE DATABASE `" + other_database + "`;",
            database=False,
        )
        self.run_mysql(
            "",
            "USE `" + other_database + "`; "
            "CREATE TABLE user_profiles ("
            "id BIGINT NOT NULL PRIMARY KEY"
            ") ENGINE=InnoDB;",
            database=False,
        )
        self.execute(
            "CREATE TABLE user_profile_allergens ("
            "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
            "user_profile_id BIGINT NOT NULL,"
            "allergen VARCHAR(255) NOT NULL,"
            "CONSTRAINT uk_user_profile_allergen "
            "UNIQUE (user_profile_id, allergen),"
            "INDEX idx_user_profile_allergen_profile (user_profile_id),"
            "CONSTRAINT fk_user_profile_allergen_profile "
            "FOREIGN KEY (user_profile_id) REFERENCES `"
            + other_database
            + "`.user_profiles(id) ON DELETE CASCADE"
            ") ENGINE=InnoDB;"
        )
        result = self.execute_migration()
        self.assertNotEqual(result.returncode, 0)
        self.assertTrue("FK" in result.stderr or "foreign" in result.stderr)


if __name__ == "__main__":
    unittest.main()
