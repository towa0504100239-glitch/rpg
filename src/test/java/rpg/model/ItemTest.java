package rpg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import rpg.enums.Rarity;

class ItemTest {
    private static final Job WARRIOR = new Job(1, "戦士", 120, 20, 15);

    @Test
    void initializesAllAttributes() {
        Item item = new Item(42, "テスト用", Rarity.RARE, 30, 40, 5, 8, 7.5);

        assertEquals(42, item.getId());
        assertEquals("テスト用", item.getName());
        assertSame(Rarity.RARE, item.getRarity());
        assertEquals(30, item.getHealHp());
        assertEquals(40, item.getBonusHp());
        assertEquals(5, item.getBonusAtk());
        assertEquals(8, item.getBonusDef());
        assertEquals(7.5, item.getDropRate());
    }

    @ParameterizedTest
    @CsvSource({"40, 110", "30, 120", "10, 120", "0, 120"})
    void healingIsCappedAtMaxHp(int damage, int expectedHp) {
        Player player = new Player(1, "勇者", WARRIOR);
        player.takeDamage(damage);
        Item potion = new Item(1, "回復薬", Rarity.COMMON, 30, 0, 0, 0, 50.0);

        potion.applyEffect(player);

        assertEquals(120, player.getMaxHp());
        assertEquals(expectedHp, player.getHp());
    }

    @Test
    void increasesCurrentHpByTheSameAmountAsMaxHp() {
        Player player = new Player(1, "勇者", WARRIOR);
        player.takeDamage(20);
        Item fruit = new Item(5, "生命の実", Rarity.EPIC, 0, 30, 0, 0, 4.0);

        fruit.applyEffect(player);

        assertEquals(150, player.getMaxHp());
        assertEquals(130, player.getHp());
    }

    @ParameterizedTest
    @CsvSource({"3, 力の実, 5, 0, 25, 15", "4, 守りの実, 0, 5, 20, 20"})
    void increasesOnlyTheTargetedCombatStat(int id, String name, int bonusAtk, int bonusDef,
        int expectedAtk, int expectedDef) {
        Player player = new Player(1, "勇者", WARRIOR);
        Item fruit = new Item(id, name, Rarity.RARE, 0, 0, bonusAtk, bonusDef, 7.5);

        fruit.applyEffect(player);

        assertEquals(expectedAtk, player.getAtk());
        assertEquals(expectedDef, player.getDef());
    }

    @Test
    void appliesAllEffectsOfTheLegendaryFruitWithoutChangingQuantity() {
        Player player = new Player(1, "勇者", WARRIOR);
        player.takeDamage(40);
        Item fruit = new Item(6, "万能の実", Rarity.LEGENDARY, 0, 50, 10, 10, 1.0);
        player.getInventory().addItem(fruit.getId());

        fruit.applyEffect(player);

        assertEquals(170, player.getMaxHp());
        assertEquals(130, player.getHp());
        assertEquals(30, player.getAtk());
        assertEquals(25, player.getDef());
        assertEquals(1, player.getInventory().getQuantity(fruit.getId()));
    }

    @Test
    void appliesEffectsInDesignOrder() {
        List<String> effects = new ArrayList<>();
        Player player = new Player(1, "勇者", WARRIOR) {
            @Override
            public void increaseMaxHp(int amount) {
                effects.add("maxHp");
            }

            @Override
            public void increaseAtk(int amount) {
                effects.add("atk");
            }

            @Override
            public void increaseDef(int amount) {
                effects.add("def");
            }

            @Override
            public void heal(int amount) {
                effects.add("heal");
            }
        };
        Item item = new Item(42, "テスト用", Rarity.RARE, 30, 40, 5, 8, 7.5);

        item.applyEffect(player);

        assertEquals(List.of("maxHp", "atk", "def", "heal"), effects);
    }

    @ParameterizedTest
    @CsvSource({"COMMON, false", "UNCOMMON, false", "RARE, true", "EPIC, true", "LEGENDARY, true"})
    void determinesWhetherRarityHasHint(Rarity rarity, boolean expected) {
        Item item = new Item(42, "テスト用", rarity, 0, 0, 0, 0, 1.0);

        assertEquals(expected, item.hasHint());
    }
}
