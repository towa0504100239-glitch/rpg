package rpg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class InventoryTest {
    private final Inventory inventory = new Inventory();

    @Test
    void addsNewAndRepeatedItemsById() {
        inventory.addItem(1);
        assertTrue(inventory.hasItem(1));
        assertEquals(1, inventory.getQuantity(1));

        inventory.addItem(1);
        inventory.addItem(2);

        assertEquals(Map.of(1, 2, 2, 1), inventory.getItems());
    }

    @Test
    void removingAnItemDecrementsItsQuantity() {
        inventory.addItem(1);
        inventory.addItem(1);

        assertTrue(inventory.removeItem(1));
        assertEquals(1, inventory.getQuantity(1));
    }

    @Test
    void removingTheLastItemRemovesItsEntry() {
        inventory.addItem(1);
        inventory.addItem(2);

        assertTrue(inventory.removeItem(1));
        assertFalse(inventory.hasItem(1));
        assertEquals(0, inventory.getQuantity(1));
        assertEquals(Map.of(2, 1), inventory.getItems());
    }

    @Test
    void cannotRemoveAnUnownedItem() {
        inventory.addItem(1);

        assertFalse(inventory.removeItem(2));
        assertEquals(Map.of(1, 1), inventory.getItems());
    }

    @Test
    void returnedMapIsAnIndependentCopy() {
        inventory.addItem(1);
        Map<Integer, Integer> copy = inventory.getItems();

        copy.remove(1);
        copy.put(2, 3);
        inventory.addItem(3);

        assertEquals(Map.of(1, 1, 3, 1), inventory.getItems());
        assertEquals(Map.of(2, 3), copy);
    }
}
