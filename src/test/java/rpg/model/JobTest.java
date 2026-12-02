package rpg.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JobTest {
    @Test
    void constructorInitializesAllWarriorAttributes() {
        Job warrior = new Job(1, "戦士", 120, 20, 15);

        assertEquals(1, warrior.getId());
        assertEquals("戦士", warrior.getName());
        assertEquals(120, warrior.getBaseHp());
        assertEquals(20, warrior.getBaseAtk());
        assertEquals(15, warrior.getBaseDef());
    }
}
