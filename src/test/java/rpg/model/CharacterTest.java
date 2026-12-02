package rpg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CharacterTest {
    @Test
    void damageStopsAtZeroAndCharacterDies() {
        Character character = new TestCharacter(20, 100);

        assertTrue(character.isAlive());
        character.takeDamage(30);

        assertEquals(0, character.getHp());
        assertFalse(character.isAlive());
    }

    @Test
    void healingStopsAtMaxHp() {
        Character character = new TestCharacter(80, 100);

        character.heal(30);

        assertEquals(100, character.getHp());
        assertEquals(100, character.getMaxHp());
    }

    @Test
    void increasingMaxHpRaisesCurrentHpByTheSameAmount() {
        Character character = new TestCharacter(80, 100);

        character.increaseMaxHp(20);

        assertEquals(120, character.getMaxHp());
        assertEquals(100, character.getHp());
    }

    @Test
    void increasesAttackAndDefense() {
        Character character = new TestCharacter(100, 100);

        character.increaseAtk(5);
        character.increaseDef(3);

        assertEquals("Hero", character.getName());
        assertEquals(25, character.getAtk());
        assertEquals(18, character.getDef());
    }

    @Test
    void initialHpIsClampedToValidRange() {
        assertEquals(0, new TestCharacter(-1, 100).getHp());
        assertEquals(100, new TestCharacter(101, 100).getHp());

        Character character = new TestCharacter(10, -1);
        assertEquals(0, character.getMaxHp());
        assertFalse(character.isAlive());
    }

    @Test
    void nonPositiveAmountsLeaveStatsUnchanged() {
        Character character = new TestCharacter(80, 100);

        character.takeDamage(-10);
        character.heal(-10);
        character.increaseMaxHp(-10);
        character.increaseAtk(-10);
        character.increaseDef(-10);
        character.takeDamage(0);

        assertEquals(80, character.getHp());
        assertEquals(100, character.getMaxHp());
        assertEquals(20, character.getAtk());
        assertEquals(15, character.getDef());
    }

    @Test
    void largeIncreasesDoNotOverflow() {
        Character character = new TestCharacter(80, 100);

        character.increaseMaxHp(Integer.MAX_VALUE);
        character.increaseAtk(Integer.MAX_VALUE);
        character.increaseDef(Integer.MAX_VALUE);

        assertEquals(Integer.MAX_VALUE, character.getMaxHp());
        assertEquals(Integer.MAX_VALUE - 20, character.getHp());
        assertEquals(Integer.MAX_VALUE, character.getAtk());
        assertEquals(Integer.MAX_VALUE, character.getDef());
    }

    private static final class TestCharacter extends Character {
        private TestCharacter(int hp, int maxHp) {
            super("Hero", hp, maxHp, 20, 15);
        }
    }
}
