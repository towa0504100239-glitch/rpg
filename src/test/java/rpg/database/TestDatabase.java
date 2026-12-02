package rpg.database;

import org.testcontainers.mariadb.MariaDBContainer;
import org.testcontainers.utility.MountableFile;

final class TestDatabase {
    private TestDatabase() {
    }

    static MariaDBContainer newContainer() {
        MariaDBContainer database = new MariaDBContainer("mariadb:11.4");
        database.withDatabaseName("rpg");
        database.withCopyFileToContainer(MountableFile.forHostPath("sql/001_create_tables.sql"),
            "/docker-entrypoint-initdb.d/001_create_tables.sql");
        database.withCopyFileToContainer(MountableFile.forHostPath("sql/002_seed_data.sql"),
            "/docker-entrypoint-initdb.d/002_seed_data.sql");
        return database;
    }
}
