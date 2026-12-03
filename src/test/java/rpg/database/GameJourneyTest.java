package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

class GameJourneyTest {
    @Test
    void newSaveEscapesReloadsAndCompletesAllFiveFloors() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            Random random = new Random(1) {
                private int eventCount;

                @Override
                public int nextInt(int bound) {
                    return switch (bound) {
                        case 100 -> eventCount++ == 0 ? 0 : 40;
                        case 10000 -> 9999;
                        case 3 -> 1;
                        default -> 0;
                    };
                }

                @Override
                public double nextDouble() {
                    return 0.5;
                }
            };
            run(db, random, "1\n一人目\n1\n1\n2\n1\n3\n0\n0\n");
            var first = db.getPlayers().getFirst();
            assertEquals(2, first.getInventory().getQuantity(1));
            assertEquals(119, first.getHp());
            assertEquals(0, first.getProgress());
            var routes = db.loadRoutes(first.getId());
            assertEquals(EventType.ENEMY, routes.getFirst().getEventType());
            assertEquals(6, routes.get(1).getItemId());

            run(db, random, "1\n二人目\n3\n0\n0\n");
            var second = db.getPlayers().getLast();
            assertEquals(3, second.getInventory().getQuantity(1));

            String explore = "2\n" + first.getId() + "\n2\n4\n6\n"
                + "1\n4\n6\n".repeat(23) + "1\n1\n1\n0\n";
            run(db, random, explore);
            var cleared = db.loadPlayer(first.getId());
            assertEquals(PlayerStatus.CLEARED, cleared.getStatus());
            assertEquals(5, cleared.getFloor());
            assertEquals(5, cleared.getProgress());
            assertEquals(1, cleared.getKillCount());
            assertTrue(db.loadRoutes(first.getId()).isEmpty());
            assertEquals(PlayerStatus.PLAYING, db.loadPlayer(second.getId()).getStatus());
            assertEquals(0, db.loadPlayer(second.getId()).getProgress());
        }
    }

    @Test
    void interruptingBossBattleLeavesThePreBattleSaveIntact() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            var player = new Player(0, "再開", db.getJobs().getFirst(), 150, 150, 225, 40,
                5, 5, 0, PlayerStatus.PLAYING, new Inventory());
            int id = db.createPlayer(player, List.of());
            String resume = "2\n" + id + "\n";
            for (int attempt = 0; attempt < 2; attempt++) {
                assertThrows(NoSuchElementException.class, () -> run(db, new Random(1), resume + "1\n"));
                var saved = db.loadPlayer(id);
                assertEquals(150, saved.getHp());
                assertEquals(PlayerStatus.PLAYING, saved.getStatus());
                assertEquals(0, saved.getKillCount());
                assertTrue(db.loadRoutes(id).isEmpty());
            }
            run(db, new Random(1), resume + "1\n1\n0\n");
            assertEquals(PlayerStatus.CLEARED, db.loadPlayer(id).getStatus());
        }
    }

    @Test
    void resumesAnOlderSavePastTheNewFloorLimit() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            var player = new Player(0, "再開", db.getJobs().getFirst(), 80, 120, 20, 15,
                2, 11, 0, PlayerStatus.PLAYING, new Inventory());
            int id = db.createPlayer(player, List.of());
            run(db, new Random(1), "2\n" + id + "\n0\n0\n");
            var resumed = db.loadPlayer(id);
            assertEquals(3, resumed.getFloor());
            assertEquals(0, resumed.getProgress());
            assertEquals(140, resumed.getHp());
            assertEquals(3, db.loadRoutes(id).size());
        }
    }

    private void run(Database db, Random random, String commands) throws Exception {
        try (var input = new Scanner(commands)) {
            new Game(db, input, random).start();
        }
    }
}
