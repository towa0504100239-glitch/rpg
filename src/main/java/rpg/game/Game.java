package rpg.game;

import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import rpg.database.Database;
import rpg.enums.MonsterType;
import rpg.enums.PlayerStatus;
import rpg.model.Item;
import rpg.model.Job;
import rpg.model.Player;

public class Game {
    private final Database database;
    private final Scanner scanner;
    private final Random random;
    private final Dungeon dungeon;
    private final List<Item> items;
    private Player player;

    public Game(Database database, Scanner scanner, Random random) throws SQLException {
        this.database = database;
        this.scanner = scanner;
        this.random = random;
        items = database.getItems();
        dungeon = new Dungeon(random, items, database.getMonsterIds(MonsterType.NORMAL),
            database.getMonsterIds(MonsterType.MIMIC).getFirst());
    }

    public void start() throws SQLException {
        while (true) {
            showMainMenu();
            if (!scanner.hasNextLine()) {
                return;
            }
            switch (scanner.nextLine().trim()) {
                case "1" -> createNewGame();
                case "2" -> loadGame();
                case "0" -> { return; }
                default -> System.out.println("メニューから選んでください。");
            }
        }
    }

    private void showMainMenu() {
        System.out.println("1 新しいゲーム  2 ロード  0 終了");
    }

    private void createNewGame() throws SQLException {
        System.out.println("プレイヤー名を入力してください。");
        String name = scanner.nextLine().trim();
        if (name.isEmpty() || name.codePointCount(0, name.length()) > 50) {
            System.out.println("名前は1〜50文字で入力してください。");
            return;
        }
        List<Job> jobs = database.getJobs();
        for (Job job : jobs) {
            System.out.printf("%d %s HP %d 攻撃 %d 防御 %d%n", job.getId(), job.getName(),
                job.getBaseHp(), job.getBaseAtk(), job.getBaseDef());
        }
        System.out.println("職業の番号を入力してください。");
        String selected = scanner.nextLine().trim();
        for (Job job : jobs) {
            if (Integer.toString(job.getId()).equals(selected)) {
                Item potion = items.stream().filter(item -> "回復薬".equals(item.getName())).findFirst().orElseThrow();
                Player initial = new Player(0, name, job);
                initial.getInventory().addItem(potion.getId(), 3);
                int id = database.createPlayer(initial, dungeon.generateRoutes(initial));
                player = database.loadPlayer(id);
                dungeon.restoreRoutes(database.loadRoutes(id));
                return;
            }
        }
        System.out.println("該当する職業がありません。");
    }

    private void loadGame() throws SQLException {
        List<Player> saves = database.getPlayers().stream()
            .filter(save -> save.getStatus() == PlayerStatus.PLAYING).toList();
        if (saves.isEmpty()) {
            System.out.println("再開できるセーブがありません。");
            return;
        }
        for (Player save : saves) {
            System.out.printf("%d %s %d階%n", save.getId(), save.getName(), save.getFloor());
        }
        System.out.println("セーブの番号を入力してください。");
        String selected = scanner.nextLine().trim();
        for (Player save : saves) {
            if (Integer.toString(save.getId()).equals(selected)) {
                player = database.loadPlayer(save.getId());
                if (player.getStatus() == PlayerStatus.PLAYING) {
                    dungeon.restoreRoutes(database.loadRoutes(player.getId()));
                } else {
                    player = null;
                }
                return;
            }
        }
        System.out.println("指定されたセーブは再開できません。");
    }
}
