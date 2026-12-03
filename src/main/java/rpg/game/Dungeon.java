package rpg.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.enums.EventType;
import rpg.model.Item;
import rpg.model.Player;
import rpg.model.Route;

public class Dungeon {
    private static final int MAX_FLOOR = 5;
    private static final int MAX_PROGRESS = 15;
    private static final int ROUTE_COUNT = 3;

    private final Random random;
    private final List<Item> items;
    private final List<Integer> normalMonsterIds;
    private final int mimicId;
    private List<Route> routes = List.of();

    public Dungeon(Random random, List<Item> items, List<Integer> normalMonsterIds, int mimicId) {
        this.random = random;
        this.items = List.copyOf(items);
        this.normalMonsterIds = List.copyOf(normalMonsterIds);
        this.mimicId = mimicId;
        if (this.normalMonsterIds.isEmpty()) {
            throw new IllegalArgumentException("No normal monsters in the master data");
        }
    }

    public List<Route> generateRoutes(Player player) {
        List<Route> generated = new ArrayList<>(ROUTE_COUNT);
        for (int direction = 1; direction <= ROUTE_COUNT; direction++) {
            EventType event = drawEvent();
            Integer monsterId = null;
            Integer itemId = null;
            if (event == EventType.ENEMY) {
                monsterId = drawMonster();
            } else if (event == EventType.CHEST) {
                itemId = drawItem().getId();
                if (random.nextInt(3) == 0) {
                    monsterId = mimicId;
                }
            }
            generated.add(new Route(0, player.getId(), direction, event, monsterId, itemId));
        }
        routes = List.copyOf(generated);
        return routes;
    }

    public Route getRoute(int direction) {
        return routes.stream().filter(route -> route.getDirection() == direction).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No route for direction " + direction));
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public void restoreRoutes(List<Route> savedRoutes) {
        routes = List.copyOf(savedRoutes);
    }

    public boolean isFloorCompleted(Player player) {
        return player.getProgress() >= MAX_PROGRESS;
    }

    public boolean isBossReached(Player player) {
        return player.getFloor() == MAX_FLOOR && isFloorCompleted(player);
    }

    private EventType drawEvent() {
        int roll = random.nextInt(100);
        if (roll < 40) {
            return EventType.ENEMY;
        }
        if (roll < 70) {
            return EventType.CHEST;
        }
        if (roll < 80) {
            return EventType.HEAL;
        }
        if (roll < 90) {
            return EventType.TRAP;
        }
        return EventType.EMPTY;
    }

    private Item drawItem() {
        int roll = random.nextInt(10000);
        long cumulative = 0;
        for (Item item : items) {
            cumulative += Math.round(item.getDropRate() * 100);
            if (roll < cumulative) {
                return item;
            }
        }
        throw new IllegalStateException("Item drop rates do not cover the full roll");
    }

    private int drawMonster() {
        return normalMonsterIds.get(random.nextInt(normalMonsterIds.size()));
    }
}
