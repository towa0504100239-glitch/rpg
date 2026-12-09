package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import rpg.game.Game;
import rpg.model.Player;

class GameMenuTest {
    private static final String NOT_RESUMABLE = "指定されたセーブは再開できません。";

    @Test
    void invalidChoicesAndNewGamesUseIndependentSaveSlots() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            menu(db, "1\n\n1\nX\n999\n1\n勇者\n2\n0\n");
            menu(db, "1\n盗賊A\n3\n0\n");
            var saves = db.getPlayers();
            assertEquals(2, saves.size());
            assertEquals("魔法使い", saves.getFirst().getJob().getName());
            assertEquals(3, saves.getFirst().getInventory().getQuantity(1));
            assertEquals(3, db.loadRoutes(saves.getFirst().getId()).size());
            var finished = saves.getLast();
            finished.clearGame();
            db.saveGame(finished, List.of());
            // Only the first save is resumable, so slot 2 does not exist.
            assertTrue(menu(db, "2\n2\n0\n").contains(NOT_RESUMABLE));
            menu(db, "2\n1\n0\n");
            assertEquals(2, db.getPlayers().size());
        }
    }

    @Test
    void loadScreenNumbersResumableSavesFromOne() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            var job = db.getJobs().getFirst();
            int deleted = db.createPlayer(new Player(0, "削除済み", job));
            int older = db.createPlayer(new Player(0, "古い", job));
            int newer = db.createPlayer(new Player(0, "新しい", job));
            db.deleteSave(deleted);

            String output = menu(db, "2\n2\n0\n0\n");
            assertTrue(output.contains("1 古い 1階"));
            assertTrue(output.contains("2 新しい 1階"));
            assertFalse(output.contains(older + " 古い 1階"));
            assertTrue(output.contains("新しい  1階"), "slot 2 resumes the newer save");
            assertFalse(output.contains(NOT_RESUMABLE));

            assertTrue(menu(db, "2\n1\n0\n0\n").contains("古い  1階"));
            assertTrue(menu(db, "2\n0\n0\n").contains(NOT_RESUMABLE));
            assertTrue(menu(db, "2\n" + newer + "\n0\n").contains(NOT_RESUMABLE), "player ids are not slots");
            assertTrue(menu(db, "2\nX\n0\n").contains(NOT_RESUMABLE));

            db.deleteSave(older);
            db.deleteSave(newer);
            assertTrue(menu(db, "2\n0\n").contains("再開できるセーブがありません。"));
        }
    }

    private String menu(Database db, String commands) throws Exception {
        PrintStream original = System.out;
        var captured = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(commands);
            var out = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            System.setOut(out);
            new Game(db, scanner, new Random(1)).start();
        } finally {
            System.setOut(original);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }
}
