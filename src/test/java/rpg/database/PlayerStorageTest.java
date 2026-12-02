package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import rpg.enums.EventType;
import rpg.enums.PlayerStatus;
import rpg.model.Inventory;
import rpg.model.Job;
import rpg.model.Player;

class PlayerStorageTest {
    @Test
    void createsSeparateSavesAndLoadsTheirState() throws SQLException {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            Job job = new Job(1, "戦士", 120, 20, 15);
            int first = db.createPlayer(new Player(0, "A", job, 67, 140, 25, 20,
                2, 4, 3, PlayerStatus.PLAYING, new Inventory()));
            int second = db.createPlayer(new Player(0, "B", job));
            assertNotEquals(first, second);
            assertTrue(db.loadRoutes(second).isEmpty());
            assertTrue(db.loadInventory(second).getItems().isEmpty());
            try (var connection = db.getConnection();
                var items = connection.prepareStatement("INSERT INTO player_items VALUES (?,1,4),(?,2,2)");
                var route = connection.prepareStatement("""
                    INSERT INTO routes (player_id,direction,event_type,monster_id,item_id)
                    VALUES (?,1,'CHEST',NULL,3),(?,2,'ENEMY',1,NULL)
                    """)) {
                items.setInt(1, first);
                items.setInt(2, first);
                items.executeUpdate();
                route.setInt(1, first);
                route.setInt(2, first);
                route.executeUpdate();
            }

            assertEquals(List.of(first, second), db.getPlayers().stream().map(Player::getId).toList());
            Player loaded = db.loadPlayer(first);
            assertEquals("A", loaded.getName());
            assertEquals("戦士", loaded.getJob().getName());
            assertEquals(67, loaded.getHp());
            assertEquals(140, loaded.getMaxHp());
            assertEquals(25, loaded.getAtk());
            assertEquals(20, loaded.getDef());
            assertEquals(2, loaded.getFloor());
            assertEquals(4, loaded.getProgress());
            assertEquals(3, loaded.getKillCount());
            assertEquals(PlayerStatus.PLAYING, loaded.getStatus());
            assertEquals(Map.of(1, 4, 2, 2), loaded.getInventory().getItems());
            assertEquals(loaded.getInventory().getItems(), db.loadInventory(first).getItems());
            var routes = db.loadRoutes(first);
            assertEquals(2, routes.size());
            assertEquals(EventType.CHEST, routes.getFirst().getEventType());
            assertNull(routes.getFirst().getMonsterId());
            assertEquals(3, routes.getFirst().getItemId());
            assertNull(routes.getLast().getItemId());
            assertEquals(1, routes.getLast().getMonsterId());
            assertThrows(SQLException.class, () -> db.loadPlayer(-1));
        }
    }
}
