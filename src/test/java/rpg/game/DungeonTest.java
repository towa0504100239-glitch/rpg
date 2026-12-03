package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import rpg.enums.EventType;
import rpg.enums.Rarity;
import rpg.model.Item;
import rpg.model.Job;
import rpg.model.Player;

class DungeonTest {
    private final Player player = new Player(12, "Test", new Job(1, "戦士", 120, 20, 15));

    private Dungeon dungeon(int... rolls) {
        Random random = new Random(0) {
            private int index;

            @Override
            public int nextInt(int bound) {
                int roll = rolls[index++];
                assertTrue(roll >= 0 && roll < bound);
                return roll;
            }
        };
        var items = List.of(new Item(11, "A", Rarity.COMMON, 0, 0, 0, 0, 92.5),
            new Item(22, "B", Rarity.RARE, 0, 0, 0, 0, 7.5));
        return new Dungeon(random, items, List.of(7, 9, 13, 17), 25);
    }

    @Test
    void drawsEnemiesAndChestsAtBoundaries() {
        Dungeon dungeon = dungeon(39, 3, 40, 9249, 1, 69, 9250, 0);
        var routes = dungeon.generateRoutes(player);
        assertEquals(3, routes.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(i + 1, routes.get(i).getDirection());
            assertEquals(12, routes.get(i).getPlayerId());
        }
        assertEquals(EventType.ENEMY, dungeon.getRoute(1).getEventType());
        assertEquals(17, dungeon.getRoute(1).getMonsterId());
        assertNull(dungeon.getRoute(1).getItemId());
        assertEquals(11, dungeon.getRoute(2).getItemId());
        assertFalse(dungeon.getRoute(2).isMimic());
        assertEquals(22, dungeon.getRoute(3).getItemId());
        assertEquals(25, dungeon.getRoute(3).getMonsterId());
        assertTrue(dungeon.getRoute(3).isMimic());
    }

    @Test
    void drawsUtilityEventsAndRestoresWithoutRerolling() {
        Dungeon dungeon = dungeon(70, 80, 90, 79, 89, 99);
        var first = dungeon.generateRoutes(player);
        var second = dungeon.generateRoutes(player);
        for (var choices : List.of(first, second)) {
            assertEquals(List.of(EventType.HEAL, EventType.TRAP, EventType.EMPTY),
                choices.stream().map(route -> route.getEventType()).toList());
        }
        var saved = new ArrayList<>(first.reversed());
        dungeon.restoreRoutes(saved);
        saved.clear();
        assertEquals(first.getFirst(), dungeon.getRoute(1));
        assertEquals(3, dungeon.getRoutes().size());
        dungeon.restoreRoutes(List.of());
        assertTrue(dungeon.getRoutes().isEmpty());
    }

    @Test
    void distinguishesFloorEndFromFinalBoss() {
        Dungeon dungeon = dungeon();
        for (int floor = 1; floor <= 5; floor++) {
            for (int progress = 0; progress < 15; progress++) {
                assertFalse(dungeon.isFloorCompleted(player));
                assertFalse(dungeon.isBossReached(player));
                player.advance();
            }
            assertTrue(dungeon.isFloorCompleted(player));
            assertEquals(floor == 5, dungeon.isBossReached(player));
            player.nextFloor();
        }
    }
}
