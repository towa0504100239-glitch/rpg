package rpg.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class EnumsTest {
    @Test
    void playerStatusConstantsMatchDesign() {
        assertArrayEquals(new PlayerStatus[] {
            PlayerStatus.PLAYING, PlayerStatus.CLEARED, PlayerStatus.GAME_OVER
        }, PlayerStatus.values());
    }

    @Test
    void playerStatusValueOfRecognizesEachName() {
        assertSame(PlayerStatus.PLAYING, PlayerStatus.valueOf("PLAYING"));
        assertSame(PlayerStatus.CLEARED, PlayerStatus.valueOf("CLEARED"));
        assertSame(PlayerStatus.GAME_OVER, PlayerStatus.valueOf("GAME_OVER"));
    }

    @Test
    void monsterTypeConstantsMatchDesign() {
        assertArrayEquals(new MonsterType[] {
            MonsterType.NORMAL, MonsterType.MIMIC, MonsterType.BOSS
        }, MonsterType.values());
    }

    @Test
    void monsterTypeValueOfRecognizesEachName() {
        assertSame(MonsterType.NORMAL, MonsterType.valueOf("NORMAL"));
        assertSame(MonsterType.MIMIC, MonsterType.valueOf("MIMIC"));
        assertSame(MonsterType.BOSS, MonsterType.valueOf("BOSS"));
    }

    @Test
    void rarityConstantsMatchDesign() {
        assertArrayEquals(new Rarity[] {
            Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY
        }, Rarity.values());
    }

    @Test
    void rarityValueOfRecognizesEachName() {
        assertSame(Rarity.COMMON, Rarity.valueOf("COMMON"));
        assertSame(Rarity.UNCOMMON, Rarity.valueOf("UNCOMMON"));
        assertSame(Rarity.RARE, Rarity.valueOf("RARE"));
        assertSame(Rarity.EPIC, Rarity.valueOf("EPIC"));
        assertSame(Rarity.LEGENDARY, Rarity.valueOf("LEGENDARY"));
    }

    @Test
    void eventTypeConstantsMatchDesign() {
        assertArrayEquals(new EventType[] {
            EventType.ENEMY, EventType.CHEST, EventType.HEAL, EventType.TRAP, EventType.EMPTY
        }, EventType.values());
    }

    @Test
    void eventTypeValueOfRecognizesEachName() {
        assertSame(EventType.ENEMY, EventType.valueOf("ENEMY"));
        assertSame(EventType.CHEST, EventType.valueOf("CHEST"));
        assertSame(EventType.HEAL, EventType.valueOf("HEAL"));
        assertSame(EventType.TRAP, EventType.valueOf("TRAP"));
        assertSame(EventType.EMPTY, EventType.valueOf("EMPTY"));
    }

    @Test
    void battleResultConstantsMatchDesign() {
        assertArrayEquals(new BattleResult[] {
            BattleResult.VICTORY, BattleResult.DEFEAT, BattleResult.ESCAPED
        }, BattleResult.values());
    }

    @Test
    void battleResultValueOfRecognizesEachName() {
        assertSame(BattleResult.VICTORY, BattleResult.valueOf("VICTORY"));
        assertSame(BattleResult.DEFEAT, BattleResult.valueOf("DEFEAT"));
        assertSame(BattleResult.ESCAPED, BattleResult.valueOf("ESCAPED"));
    }
}
