package rpg.model;

import java.util.HashMap;
import java.util.Map;

public class Inventory {
    private final Map<Integer, Integer> items = new HashMap<>();

    public void addItem(int itemId) {
        addItem(itemId, 1);
    }

    public void addItem(int itemId, int quantity) {
        if (quantity > 0) {
            items.merge(itemId, quantity, Math::addExact);
        }
    }

    public boolean removeItem(int itemId) {
        int quantity = getQuantity(itemId);
        if (quantity == 0) {
            return false;
        }
        if (quantity == 1) {
            items.remove(itemId);
        } else {
            items.put(itemId, quantity - 1);
        }
        return true;
    }

    public int getQuantity(int itemId) {
        return items.getOrDefault(itemId, 0);
    }

    public boolean hasItem(int itemId) {
        return items.containsKey(itemId);
    }

    public Map<Integer, Integer> getItems() {
        return new HashMap<>(items);
    }
}
