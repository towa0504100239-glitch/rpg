package rpg.game;

import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import rpg.database.Database;
import rpg.enums.BattleResult;
import rpg.enums.MonsterType;
import rpg.enums.PlayerStatus;
import rpg.model.Item;
import rpg.model.Job;
import rpg.model.Player;
import rpg.model.Route;

public class Game {
    private final Database database;
    private final Scanner scanner;
    private final Random random;
    private final Dungeon dungeon;
    private final List<Item> items;
    private Player player;
    private final int bossId;

    public Game(Database database, Scanner scanner, Random random) throws SQLException {
        this.database = database;
        this.scanner = scanner;
        this.random = random;
        items = database.getItems();
        bossId = database.getMonsterIds(MonsterType.BOSS).getFirst();
        dungeon = new Dungeon(random, items, database.getMonsterIds(MonsterType.NORMAL),
            database.getMonsterIds(MonsterType.MIMIC).getFirst());
    }

    public void start() throws SQLException {
        while (true) {
            showMainMenu();
            if (!scanner.hasNextLine()) {
                return;
            }
            player = null;
            switch (scanner.nextLine().trim()) {
                case "1" -> createNewGame();
                case "2" -> loadGame();
                case "0" -> { return; }
                default -> System.out.println("メニューから選んでください。");
            }
            if (player != null) {
                gameLoop();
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
        // Slots are numbered from 1 in creation order, independent of player ids.
        for (int slot = 1; slot <= saves.size(); slot++) {
            Player save = saves.get(slot - 1);
            System.out.printf("%d %s %d階%n", slot, save.getName(), save.getFloor());
        }
        System.out.println("セーブの番号を入力してください。");
        String selected = scanner.nextLine().trim();
        for (int slot = 1; slot <= saves.size(); slot++) {
            if (Integer.toString(slot).equals(selected)) {
                player = database.loadPlayer(saves.get(slot - 1).getId());
                if (player.getStatus() == PlayerStatus.PLAYING) {
                    if (dungeon.isFloorCompleted(player) && !dungeon.isBossReached(player)) {
                        // Older saves can already exceed the new room limit.
                        player.nextFloor();
                        dungeon.restoreRoutes(List.of());
                    } else {
                        dungeon.restoreRoutes(database.loadRoutes(player.getId()));
                    }
                } else {
                    player = null;
                }
                return;
            }
        }
        System.out.println("指定されたセーブは再開できません。");
    }

    private void gameLoop() throws SQLException {
        while (player.getStatus() == PlayerStatus.PLAYING) {
            if (dungeon.isBossReached(player)) {
                System.out.println("最終ボスが現れました！");
                BattleResult result = startBattle(bossId);
                if (result == BattleResult.VICTORY) {
                    player.onMonsterDefeated();
                    player.clearGame();
                } else {
                    player.gameOver();
                }
                dungeon.restoreRoutes(List.of());
                saveGame();
                break;
            }
            if (dungeon.getRoutes().isEmpty()) {
                dungeon.generateRoutes(player);
                saveGame();
            }
            showStatus();
            showRoutes();
            System.out.println("1 左  2 中央  3 右  4 所持品  0 メニューへ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            if ("0".equals(choice)) {
                return;
            }
            if ("4".equals(choice)) {
                showInventory();
                useItem();
                continue;
            }
            if (!List.of("1", "2", "3").contains(choice)) {
                System.out.println("表示された番号を選んでください。");
                continue;
            }
            boolean completed = executeEvent(dungeon.getRoute(Integer.parseInt(choice)));
            if (!player.isAlive()) {
                player.gameOver();
                dungeon.restoreRoutes(List.of());
            } else if (completed) {
                player.advance();
                if (dungeon.isBossReached(player)) {
                    dungeon.restoreRoutes(List.of());
                } else {
                    if (dungeon.isFloorCompleted(player)) {
                        player.nextFloor();
                    }
                    dungeon.generateRoutes(player);
                }
            }
            saveGame();
        }
        showResult();
    }

    private void showResult() {
        System.out.println(player.getStatus() == PlayerStatus.CLEARED ? "ダンジョンクリア！" : "ゲームオーバー");
        System.out.printf("%s  到達階 %d  撃破数 %d%n", player.getName(), player.getFloor(), player.getKillCount());
    }

    private void showStatus() {
        System.out.printf("%s  %d階 %d/5  HP %d/%d  攻撃 %d  防御 %d%n", player.getName(),
            player.getFloor(), player.getProgress(), player.getHp(), player.getMaxHp(), player.getAtk(), player.getDef());
    }

    private void showRoutes() {
        String[] directions = {"左", "中央", "右"};
        for (Route route : dungeon.getRoutes()) {
            if (route.getItemId() != null && itemById(route.getItemId()).hasHint()) {
                System.out.printf("%sの道で何かが光っています。%n", directions[route.getDirection() - 1]);
            }
        }
    }

    private Item itemById(int id) {
        return items.stream().filter(item -> item.getId() == id).findFirst().orElseThrow();
    }

    private boolean executeEvent(Route route) throws SQLException {
        if (route.getMonsterId() != null) {
            BattleResult result = startBattle(route.getMonsterId());
            if (result != BattleResult.VICTORY) {
                if (result == BattleResult.ESCAPED) {
                    System.out.println("逃走しました。同じ分岐に戻ります。");
                }
                return false;
            }
            player.onMonsterDefeated();
        }
        switch (route.getEventType()) {
            case CHEST -> {
                Item item = itemById(route.getItemId());
                player.getInventory().addItem(item.getId());
                System.out.println(item.getName() + "を獲得しました。");
            }
            case HEAL -> {
                player.heal((int) ((long) player.getMaxHp() * 30 / 100));
                System.out.println("HPが回復しました。");
            }
            case TRAP -> {
                player.takeDamage(player.getMaxHp() / 10);
                System.out.println("トラップでダメージを受けました。");
            }
            case EMPTY -> System.out.println("何もない道を進みました。");
            case ENEMY -> System.out.println("敵を倒しました。");
        }
        return true;
    }

    private BattleResult startBattle(int monsterId) throws SQLException {
        return new Battle(player, database.getMonster(monsterId, player.getFloor()), random, scanner, items).start();
    }

    private void showInventory() {
        for (Item item : items) {
            int quantity = player.getInventory().getQuantity(item.getId());
            if (quantity > 0) {
                InventoryDisplay.showItem(item, quantity);
            }
        }
    }

    private void useItem() throws SQLException {
        System.out.println("使うアイテムの番号（0で戻る）");
        String selected = scanner.nextLine().trim();
        for (Item item : items) {
            if (Integer.toString(item.getId()).equals(selected) && player.getInventory().removeItem(item.getId())) {
                ItemUseResult result = ItemUseResult.apply(item, player);
                saveGame();
                result.show(item);
                return;
            }
        }
    }

    private void saveGame() throws SQLException {
        if (player.getStatus() != PlayerStatus.PLAYING) {
            // Cleared or game-over data is not kept.
            database.deleteSave(player.getId());
            return;
        }
        database.saveGame(player, dungeon.getRoutes());
    }
}
