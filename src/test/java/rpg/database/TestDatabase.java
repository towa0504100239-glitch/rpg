package rpg.database;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.testcontainers.mariadb.MariaDBContainer;
import org.testcontainers.utility.MountableFile;

import rpg.enums.PlayerStatus;
import rpg.model.Player;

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

    /** Returns the 1-based number shown on the load screen for the given resumable save. */
    static int slotOf(Database db, int playerId) throws SQLException {
        var resumable = db.getPlayers().stream()
            .filter(save -> save.getStatus() == PlayerStatus.PLAYING).map(Player::getId).toList();
        assertTrue(resumable.contains(playerId));
        return resumable.indexOf(playerId) + 1;
    }

    /** Asserts that a finished save was removed together with its items and routes. */
    static void assertSaveDeleted(Database db, int playerId) throws SQLException {
        assertThrows(SQLException.class, () -> db.loadPlayer(playerId));
        assertTrue(db.loadInventory(playerId).getItems().isEmpty());
        assertTrue(db.loadRoutes(playerId).isEmpty());
    }
}
