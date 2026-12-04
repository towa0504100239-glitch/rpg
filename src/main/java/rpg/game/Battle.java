package rpg.game;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import rpg.enums.BattleResult;
import rpg.model.Character;
import rpg.model.Item;
import rpg.model.Monster;
import rpg.model.Player;

public class Battle {
    private static final double CRITICAL_RATE = 0.1;
    private static final double ESCAPE_RATE = 0.8;
    private static final int CRITICAL_MULTIPLIER = 2;
    private final Player player;
    private final Monster monster;
    private final Random random;
    private final Scanner scanner;
    private final List<Item> items;

    public Battle(Player player, Monster monster, Random random, Scanner scanner, List<Item> items) {
        this.player = player;
        this.monster = monster;
        this.random = random;
        this.scanner = scanner;
        this.items = List.copyOf(items);
    }

    public BattleResult start() {
        while (player.isAlive() && monster.isAlive()) {
            System.out.printf("%s HP %d / %s HP %d%n", player.getName(), player.getHp(), monster.getName(), monster.getHp());
            System.out.println(monster.isBoss() ? "1 攻撃  2 アイテム" : "1 攻撃  2 アイテム  3 逃走");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> playerAttack();
                case "2" -> {
                    if (!chooseItem()) {
                        continue;
                    }
                }
                case "3" -> {
                    if (monster.isBoss()) {
                        System.out.println("ボス戦では逃走できません。");
                        continue;
                    }
                    if (tryEscape()) {
                        return BattleResult.ESCAPED;
                    }
                    System.out.println("逃走に失敗しました。");
                }
                default -> {
                    System.out.println("表示された番号を入力してください。");
                    continue;
                }
            }
            if (monster.isAlive()) {
                monsterAttack();
            }
        }
        return player.isAlive() ? BattleResult.VICTORY : BattleResult.DEFEAT;
    }

    private void playerAttack() {
        int damage = calculateDamage(player, monster);
        monster.takeDamage(damage);
        System.out.printf("%sに%dダメージ。%n", monster.getName(), damage);
    }

    private void monsterAttack() {
        int damage = calculateDamage(monster, player);
        player.takeDamage(damage);
        System.out.printf("%sに%dダメージ。%n", player.getName(), damage);
    }

    private int calculateDamage(Character attacker, Character target) {
        long damage = Math.max(1L, (long) attacker.getAtk() - target.getDef());
        if (attacker == monster) {
            damage = Math.max(1L, damage * (80 + random.nextInt(41)) / 100);
        }
        if (isCritical()) {
            damage *= CRITICAL_MULTIPLIER;
            System.out.println("クリティカル！");
        }
        return (int) Math.min(damage, Integer.MAX_VALUE);
    }

    private boolean tryEscape() {
        return random.nextDouble() < ESCAPE_RATE;
    }

    private boolean isCritical() {
        return random.nextDouble() < CRITICAL_RATE;
    }

    private boolean chooseItem() {
        List<Item> owned = items.stream().filter(item -> player.getInventory().hasItem(item.getId())).toList();
        if (owned.isEmpty()) {
            System.out.println("所持アイテムがありません。");
            return false;
        }
        for (Item item : owned) {
            System.out.printf("%d %s ×%d%n", item.getId(), item.getName(), player.getInventory().getQuantity(item.getId()));
        }
        System.out.println("使うアイテムの番号（0で戻る）");
        String selected = scanner.nextLine().trim();
        for (Item item : owned) {
            if (Integer.toString(item.getId()).equals(selected)) {
                return useItem(item);
            }
        }
        return false;
    }

    private boolean useItem(Item item) {
        if (!player.getInventory().removeItem(item.getId())) {
            return false;
        }
        ItemUseResult result = ItemUseResult.apply(item, player);
        result.show(item);
        return true;
    }
}
