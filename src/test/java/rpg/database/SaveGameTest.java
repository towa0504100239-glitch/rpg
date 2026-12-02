package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.mariadb.MariaDBContainer;

import rpg.enums.EventType;
import rpg.model.Job;
import rpg.model.Player;
import rpg.model.Route;

class SaveGameTest {
    private static final MariaDBContainer CONTAINER = TestDatabase.newContainer();
    private static Database database;
    private Player player;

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
    void createPlayer() throws SQLException {
        Job job = new Job(1, "戦士", 120, 20, 15);
        int id = database.createPlayer(new Player(0, "Test", job));
        player = database.loadPlayer(id);
    }

    private List<Route> choices() {
        int id = player.getId();
        return List.of(new Route(0, id, 1, EventType.ENEMY, 1, null),
            new Route(0, id, 2, EventType.CHEST, 5, 2),
            new Route(0, id, 3, EventType.HEAL, null, null));
    }

    private List<String> query(String sql) throws SQLException {
        try (var connection = database.getConnection(); var statement = connection.prepareStatement(sql)) {
            statement.setInt(1, player.getId());
            List<String> values = new ArrayList<>();
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    values.add(rows.getString(1));
                }
            }
            return values;
        }
    }

    private List<String> routes() throws SQLException {
        return query("""
            SELECT CONCAT(direction,':',event_type,':',IFNULL(monster_id,'-'),':',IFNULL(item_id,'-'))
            FROM routes WHERE player_id=? ORDER BY direction
            """);
    }

    private List<String> inventory() throws SQLException {
        return query("SELECT CONCAT(item_id,':',quantity) FROM player_items WHERE player_id=? ORDER BY item_id");
    }

    @Test
    void savesChangesAndClearsRoutesAtTheEnd() throws SQLException {
        player.getInventory().addItem(1);
        database.saveGame(player, choices());
        assertEquals(List.of("1:1"), inventory());
        assertEquals(List.of("1:ENEMY:1:-", "2:CHEST:5:2", "3:HEAL:-:-"), routes());

        player.getInventory().removeItem(1);
        player.getInventory().addItem(2);
        player.getInventory().addItem(2);
        player.takeDamage(15);
        database.saveGame(player, choices());
        assertEquals(List.of("105:0"), query("SELECT CONCAT(hp,':',progress) FROM players WHERE id=?"));
        assertEquals(List.of("2:2"), inventory());
        assertEquals(List.of("1:ENEMY:1:-", "2:CHEST:5:2", "3:HEAL:-:-"), routes());

        Player restored = database.loadPlayer(player.getId());
        assertEquals(player.getHp(), restored.getHp());
        assertEquals(player.getInventory().getItems(), restored.getInventory().getItems());
        assertEquals(3, database.loadRoutes(player.getId()).size());

        player.advance();
        database.saveGame(player, List.of(new Route(0, player.getId(), 1, EventType.EMPTY, null, null)));
        assertEquals(List.of("1:EMPTY:-:-"), routes());
        player.clearGame();
        database.saveGame(player, List.of());
        assertEquals(List.of(), routes());
        assertEquals(List.of("1:CLEARED"), query("SELECT CONCAT(progress,':',status) FROM players WHERE id=?"));
    }

    @Test
    void invalidRouteRollsBackAllThreeTables() throws SQLException {
        player.getInventory().addItem(1);
        database.saveGame(player, choices());
        Player restored = database.loadPlayer(player.getId());
        assertEquals(player.getHp(), restored.getHp());
        assertEquals(player.getInventory().getItems(), restored.getInventory().getItems());
        assertEquals(3, database.loadRoutes(player.getId()).size());

        player.advance();
        player.getInventory().removeItem(1);

        Route invalid = new Route(0, player.getId(), 1, EventType.ENEMY, -1, null);
        assertThrows(SQLException.class, () -> database.saveGame(player, List.of(invalid)));

        assertEquals(List.of("0"), query("SELECT progress FROM players WHERE id=?"));
        assertEquals(List.of("1:1"), inventory());
        assertEquals(List.of("1:ENEMY:1:-", "2:CHEST:5:2", "3:HEAL:-:-"), routes());
    }
}
