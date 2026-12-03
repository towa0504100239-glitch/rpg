package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import rpg.enums.EventType;
import rpg.enums.PlayerStatus;
import rpg.game.Game;
import rpg.model.Inventory;
import rpg.model.Player;
import rpg.model.Route;

class GameBossTest {
    @Test
    void savesBeforeBattleAndResumesWithAFreshBoss() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            var db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            var job = db.getJobs().getFirst();
            var strong = new Player(0, "Test", job, 120, 120, 500, 15, 5, 14, 0,
                PlayerStatus.PLAYING, new Inventory());
            int id = db.createPlayer(strong, List.of(new Route(0, 0, 1, EventType.EMPTY, null, null)));
            try (var scanner = new Scanner("2\n" + id + "\n1\n")) {
                org.junit.jupiter.api.Assertions.assertThrows(NoSuchElementException.class,
                    () -> new Game(db, scanner, new Random(1)).start());
            }
            var checkpoint = db.loadPlayer(id);
            assertEquals(PlayerStatus.PLAYING, checkpoint.getStatus());
            assertEquals(15, checkpoint.getProgress());
            assertTrue(db.loadRoutes(id).isEmpty());
            try (var scanner = new Scanner("2\n" + id + "\n3\n1\n0\n")) {
                new Game(db, scanner, new Random(1)).start();
            }
            assertEquals(PlayerStatus.CLEARED, db.loadPlayer(id).getStatus());
            assertEquals(1, db.loadPlayer(id).getKillCount());

            var weak = new Player(0, "Test", job, 1, 120, 10, 0, 5, 15, 0,
                PlayerStatus.PLAYING, new Inventory());
            int second = db.createPlayer(weak);
            try (var scanner = new Scanner("2\n" + second + "\n1\n0\n")) {
                new Game(db, scanner, new Random(1)).start();
            }
            assertEquals(PlayerStatus.GAME_OVER, db.loadPlayer(second).getStatus());
            assertTrue(db.loadRoutes(second).isEmpty());
        }
    }
}
