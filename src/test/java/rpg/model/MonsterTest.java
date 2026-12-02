package rpg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import rpg.enums.MonsterType;

class MonsterTest {
    @ParameterizedTest
    @CsvSource({
        "スライム, NORMAL, 30, 12, 3, 1, 30, 12",
        "スライム, NORMAL, 30, 12, 3, 5, 110, 32",
        "ミミック, MIMIC, 80, 28, 10, 1, 80, 28",
        "ミミック, MIMIC, 80, 28, 10, 5, 160, 48",
        "ドラゴン, BOSS, 300, 50, 25, 1, 300, 50",
        "ドラゴン, BOSS, 300, 50, 25, 5, 380, 70"
    })
    void appliesFloorScalingToAllMonsterTypes(
        String name, MonsterType type, int baseHp, int baseAtk, int baseDef,
        int floor, int expectedMaxHp, int expectedAtk) {
        Monster monster = new Monster(1, name, baseHp, baseAtk, baseDef, type, floor);

        assertEquals(name, monster.getName());
        assertEquals(expectedMaxHp, monster.getMaxHp());
        assertEquals(expectedMaxHp, monster.getHp());
        assertEquals(expectedAtk, monster.getAtk());
        assertEquals(baseDef, monster.getDef());
    }

    @ParameterizedTest
    @CsvSource({
        "NORMAL, false, false",
        "MIMIC, false, true",
        "BOSS, true, false"
    })
    void identifiesMonsterType(MonsterType type, boolean expectedBoss, boolean expectedMimic) {
        Monster monster = new Monster(42, "テスト用", 30, 12, 3, type, 1);

        assertEquals(42, monster.getId());
        assertSame(type, monster.getType());
        assertEquals(expectedBoss, monster.isBoss());
        assertEquals(expectedMimic, monster.isMimic());
    }

    @Test
    void recreatingMonsterStartsItAtFullHp() {
        Monster dragon = new Monster(6, "ドラゴン", 300, 50, 25, MonsterType.BOSS, 5);
        dragon.takeDamage(40);
        assertEquals(340, dragon.getHp());

        Monster newDragon = new Monster(6, "ドラゴン", 300, 50, 25, MonsterType.BOSS, 5);

        assertEquals(380, newDragon.getHp());
        assertEquals(newDragon.getMaxHp(), newDragon.getHp());
    }
}
