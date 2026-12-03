package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import rpg.game.Game;

class GameMenuTest {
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
            menu(db, "2\n" + finished.getId() + "\n0\n");
            menu(db, "2\n" + saves.getFirst().getId() + "\n0\n");
            assertEquals(2, db.getPlayers().size());
        }
    }

    private void menu(Database db, String commands) throws Exception {
        try (Scanner scanner = new Scanner(commands)) {
            new Game(db, scanner, new Random(1)).start();
        }
    }
}
