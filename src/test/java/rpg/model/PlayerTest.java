package rpg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.enums.PlayerStatus;

class PlayerTest {
    private final Job warrior = new Job(1, "戦士", 120, 20, 15);
    private final Player player = new Player(7, "勇者", warrior);

    @Test
    void newPlayerStartsAtFullJobStatsWithEmptyInventory() {
        assertEquals(7, player.getId());
        assertEquals("勇者", player.getName());
        assertSame(warrior, player.getJob());
        assertEquals(120, player.getHp());
        assertEquals(120, player.getMaxHp());
        assertEquals(20, player.getAtk());
        assertEquals(15, player.getDef());
        assertEquals(1, player.getFloor());
        assertEquals(0, player.getProgress());
        assertEquals(0, player.getKillCount());
        assertEquals(PlayerStatus.PLAYING, player.getStatus());
        assertTrue(player.getInventory().getItems().isEmpty());
    }

    @Test
    void advancesAndGainsAttackAfterDefeatingAMonster() {
        player.advance();
        player.onMonsterDefeated();

        assertEquals(1, player.getProgress());
        assertEquals(1, player.getKillCount());
        assertEquals(22, player.getAtk());
    }

    @Test
    void changingFloorResetsProgressAndFullyHealsWithStatBonuses() {
        player.advance();
        player.onMonsterDefeated();
        player.takeDamage(40);
        player.getInventory().addItem(1);

        player.nextFloor();

        assertEquals(2, player.getFloor());
        assertEquals(0, player.getProgress());
        assertEquals(140, player.getMaxHp());
        assertEquals(140, player.getHp());
        assertEquals(27, player.getAtk());
        assertEquals(20, player.getDef());
        assertEquals(1, player.getKillCount());
        assertEquals(1, player.getInventory().getQuantity(1));
    }

    @Test
    void recordsTerminalStates() {
        player.clearGame();
        assertEquals(PlayerStatus.CLEARED, player.getStatus());

        Player defeated = new Player(8, "勇者", warrior);
        defeated.gameOver();
        assertEquals(PlayerStatus.GAME_OVER, defeated.getStatus());
    }

    @Test
    void restoresSavedStatsAndInventory() {
        Inventory savedInventory = new Inventory();
        savedInventory.addItem(2);
        Player restored = new Player(9, "勇者", warrior, 75, 160, 31, 25,
            3, 8, 4, PlayerStatus.PLAYING, savedInventory);

        assertEquals(9, restored.getId());
        assertSame(warrior, restored.getJob());
        assertEquals(75, restored.getHp());
        assertEquals(160, restored.getMaxHp());
        assertEquals(31, restored.getAtk());
        assertEquals(25, restored.getDef());
        assertEquals(3, restored.getFloor());
        assertEquals(8, restored.getProgress());
        assertEquals(4, restored.getKillCount());
        assertEquals(PlayerStatus.PLAYING, restored.getStatus());
        assertSame(savedInventory, restored.getInventory());
        assertEquals(1, restored.getInventory().getQuantity(2));
    }
}
