package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.mariadb.MariaDBContainer;

import rpg.enums.EventType;
import rpg.enums.PlayerStatus;
import rpg.model.Inventory;
import rpg.model.Job;
import rpg.model.Player;
import rpg.model.Route;

class SaveLimitTest {
    private static final MariaDBContainer CONTAINER = TestDatabase.newContainer();
    private static final Job WARRIOR = new Job(1, "戦士", 120, 20, 15);
    private static Database database;

    @BeforeAll
    static void start() {
        CONTAINER.start();
        database = new Database(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
    }

    @AfterAll
    static void stop() {
        CONTAINER.stop();
    }

    @BeforeEach
    void clearSaves() throws SQLException {
        try (var connection = database.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM routes");
            statement.executeUpdate("DELETE FROM player_items");
            statement.executeUpdate("DELETE FROM players");
        }
    }

    private int create(String name) throws SQLException {
        return database.createPlayer(new Player(0, name, WARRIOR));
    }

    private List<Integer> createSaves(int count) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            ids.add(create("P" + i));
        }
        return ids;
    }

    private List<Integer> saveIds() throws SQLException {
        return database.getPlayers().stream().map(Player::getId).toList();
    }

    private int count(String sql, int playerId) throws SQLException {
        try (var connection = database.getConnection(); var query = connection.prepareStatement(sql)) {
            query.setInt(1, playerId);
            try (var rows = query.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    @Test
    void keepsAllSavesUpToTheLimit() throws SQLException {
        List<Integer> ids = createSaves(Database.MAX_SAVES);

        assertEquals(5, Database.MAX_SAVES);
        assertEquals(ids, saveIds());
    }

    @Test
    void removesTheOldestSaveWhenTheSixthIsCreated() throws SQLException {
        List<Integer> ids = createSaves(Database.MAX_SAVES);

        int newest = create("P6");

        List<Integer> expected = new ArrayList<>(ids.subList(1, ids.size()));
        expected.add(newest);
        assertEquals(expected, saveIds());
        assertThrows(SQLException.class, () -> database.loadPlayer(ids.getFirst()));
    }

    @Test
    void removesSavesInCreationOrder() throws SQLException {
        List<Integer> ids = createSaves(Database.MAX_SAVES);
        // Updating an old save must not move it to the back of the queue.
        Player oldest = database.loadPlayer(ids.getFirst());
        oldest.advance();
        database.saveGame(oldest, List.of());

        int sixth = create("P6");
        int seventh = create("P7");

        assertEquals(List.of(ids.get(2), ids.get(3), ids.get(4), sixth, seventh), saveIds());
    }

    @Test
    void countsFinishedSavesAndDeletesTheirRelatedRows() throws SQLException {
        Inventory inventory = new Inventory();
        inventory.addItem(1, 2);
        Player finished = new Player(0, "Over", WARRIOR, 0, 120, 20, 15, 3, 2, 4,
            PlayerStatus.GAME_OVER, inventory);
        int oldest = database.createPlayer(finished,
            List.of(new Route(0, 0, 1, EventType.ENEMY, 1, null)));
        createSaves(Database.MAX_SAVES - 1);

        create("P6");

        assertEquals(Database.MAX_SAVES, saveIds().size());
        assertEquals(0, count("SELECT COUNT(*) FROM players WHERE id=?", oldest));
        assertEquals(0, count("SELECT COUNT(*) FROM player_items WHERE player_id=?", oldest));
        assertEquals(0, count("SELECT COUNT(*) FROM routes WHERE player_id=?", oldest));
    }

    @Test
    void deletesOnlyTheFinishedSave() throws SQLException {
        Inventory inventory = new Inventory();
        inventory.addItem(1, 2);
        int finished = database.createPlayer(new Player(0, "Done", WARRIOR, 120, 120, 20, 15, 2, 1, 0,
            PlayerStatus.PLAYING, inventory), List.of(new Route(0, 0, 1, EventType.ENEMY, 1, null)));
        int other = create("Other");

        database.deleteSave(finished);

        TestDatabase.assertSaveDeleted(database, finished);
        assertEquals(List.of(other), saveIds());
    }

    @Test
    void keepsTheOldestSaveWhenCreationFails() throws SQLException {
        List<Integer> ids = createSaves(Database.MAX_SAVES);
        Player invalid = new Player(0, "Invalid", new Job(999, "存在しない", 1, 1, 1));

        assertThrows(SQLException.class, () -> database.createPlayer(invalid));

        assertEquals(ids, saveIds());
        assertTrue(database.loadPlayer(ids.getFirst()).getName().startsWith("P"));
    }
}
