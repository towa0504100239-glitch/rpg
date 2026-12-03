package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import rpg.enums.BattleResult;
import rpg.enums.MonsterType;
import rpg.enums.Rarity;
import rpg.model.Item;
import rpg.model.Job;
import rpg.model.Monster;
import rpg.model.Player;

class BattleTest {
    private final Player player = new Player(1, "Test", new Job(1, "Warrior", 120, 20, 15));
    private final Item potion = new Item(1, "Potion", Rarity.COMMON, 30, 0, 0, 0, 50);

    private BattleResult fight(String commands, Monster monster, double... rolls) {
        Random random = new Random(0) {
            private int index;

            @Override
            public int nextInt(int bound) {
                return 0;
            }

            @Override
            public double nextDouble() {
                return rolls[index++];
            }
        };
        try (var scanner = new Scanner(commands)) {
            return new Battle(player, monster, random, scanner, List.of(potion)).start();
        }
    }

    @Test
    void normalHitThenCriticalKillSkipsCounterattack() {
        Monster monster = new Monster(1, "Enemy", 45, 22, 5, MonsterType.NORMAL, 1);
        assertEquals(BattleResult.VICTORY, fight("1\n1\n", monster, 0.1, 0.1, 0.09));
        assertEquals(115, player.getHp());
    }

    @Test
    void failedEscapeAllowsACriticalCounterattackThenEscapeSucceeds() {
        Monster monster = new Monster(1, "Enemy", 30, 22, 5, MonsterType.NORMAL, 1);
        assertEquals(BattleResult.ESCAPED, fight("3\n3\n", monster, 0.8, 0.0, 0.79));
        assertEquals(110, player.getHp());
        assertEquals(30, monster.getHp());
    }

    @Test
    void usesItemAndTakesAtLeastOneDamage() {
        player.takeDamage(50);
        player.getInventory().addItem(1);
        Monster monster = new Monster(1, "Enemy", 30, 5, 5, MonsterType.NORMAL, 1);
        assertEquals(BattleResult.ESCAPED, fight("2\n1\n3\n", monster, 0.5, 0.0));
        assertEquals(99, player.getHp());
        assertEquals(0, player.getInventory().getQuantity(1));
    }

    @Test
    void bossPreventsEscapeAndCanDefeatPlayer() {
        player.takeDamage(119);
        Monster boss = new Monster(6, "Dragon", 300, 50, 25, MonsterType.BOSS, 1);
        assertEquals(BattleResult.DEFEAT, fight("3\n1\n", boss, 0.5, 0.5));
        assertEquals(299, boss.getHp());
    }
}
