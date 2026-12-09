package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.mariadb.MariaDBContainer;

import rpg.enums.EventType;
import rpg.enums.PlayerStatus;
import rpg.game.Game;
import rpg.model.Inventory;
import rpg.model.Player;
import rpg.model.Route;

class GameExplorationTest {
    private static final MariaDBContainer CONTAINER = TestDatabase.newContainer();
    private static Database db;

    @BeforeAll
    static void start() {
        CONTAINER.start();
        db = new Database(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
    }

    @AfterAll
    static void stop() {
        CONTAINER.stop();
    }

    private int save(int hp, int progress, EventType event, Integer monster, Integer item) throws Exception {
        var player = new Player(0, "Test", db.getJobs().getFirst(), hp, 120, 100, 50,
            1, progress, 0, PlayerStatus.PLAYING, new Inventory());
        player.getInventory().addItem(1);
        return db.createPlayer(player, List.of(new Route(0, 0, 1, event, monster, item)));
    }

    private Player play(int id, String commands) throws Exception {
        try (var input = new Scanner("2\n" + TestDatabase.slotOf(db, id) + "\n" + commands + "0\n0\n")) {
            new Game(db, input, new Random(1)).start();
        }
        return db.loadPlayer(id);
    }

    @Test
    void explorationUpdatesHpAndProgress() throws Exception {
        assertEquals(120, play(save(110, 0, EventType.HEAL, null, null), "1\n").getHp());
        assertEquals(48, play(save(60, 0, EventType.TRAP, null, null), "1\n").getHp());
        var next = play(save(40, 4, EventType.EMPTY, null, null), "1\n");
        assertEquals(2, next.getFloor());
        assertEquals(0, next.getProgress());
        assertEquals(140, next.getHp());
        assertEquals(3, db.loadRoutes(next.getId()).size());
    }

    @Test
    void chestAndMimicGiveRewardAndTrapCanEndRun() throws Exception {
        var chest = play(save(90, 0, EventType.CHEST, null, 3), "1\n");
        assertEquals(1, chest.getInventory().getQuantity(3));
        var mimic = play(save(90, 0, EventType.CHEST, 5, 3), "1\n1\n");
        assertEquals(1, mimic.getKillCount());
        assertEquals(1, mimic.getProgress());
        assertEquals(1, mimic.getInventory().getQuantity(3));
        int dead = save(1, 0, EventType.TRAP, null, null);
        assertThrows(SQLException.class, () -> play(dead, "1\n"));
        TestDatabase.assertSaveDeleted(db, dead);
    }

    @Test
    void usingPotionThenEscapingPreservesTheChoice() throws Exception {
        int id = save(40, 0, EventType.ENEMY, 1, null);
        var player = play(id, "4\n1\n1\n3\n");
        assertEquals(70, player.getHp());
        assertEquals(0, player.getProgress());
        assertEquals(0, player.getInventory().getQuantity(1));
        assertEquals(1, db.loadRoutes(id).getFirst().getMonsterId());
    }
}
