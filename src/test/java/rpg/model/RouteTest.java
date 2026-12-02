package rpg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.enums.EventType;

class RouteTest {
    @Test
    void enemyHasAMonsterButIsNotAMimic() {
        Route route = new Route(7, 8, 1, EventType.ENEMY, 2, null);

        assertEquals(7, route.getId());
        assertEquals(8, route.getPlayerId());
        assertEquals(1, route.getDirection());
        assertEquals(EventType.ENEMY, route.getEventType());
        assertEquals(2, route.getMonsterId());
        assertNull(route.getItemId());
        assertFalse(route.isMimic());
    }

    @Test
    void ordinaryChestHasOnlyItsReward() {
        Route route = new Route(7, 8, 1, EventType.CHEST, null, 3);

        assertNull(route.getMonsterId());
        assertEquals(3, route.getItemId());
        assertFalse(route.isMimic());
    }

    @Test
    void chestWithAMonsterIsAMimicAndRetainsItsReward() {
        Route route = new Route(7, 8, 1, EventType.CHEST, 5, 3);

        assertEquals(5, route.getMonsterId());
        assertEquals(3, route.getItemId());
        assertTrue(route.isMimic());
    }

    @Test
    void healingRouteNeedsNeitherId() {
        Route route = new Route(7, 8, 1, EventType.HEAL, null, null);

        assertNull(route.getMonsterId());
        assertNull(route.getItemId());
        assertFalse(route.isMimic());
    }
}
