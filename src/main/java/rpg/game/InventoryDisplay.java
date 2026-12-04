package rpg.game;

import java.util.StringJoiner;

import rpg.model.Item;

final class InventoryDisplay {
    private InventoryDisplay() {
    }

    static void showItem(Item item, int quantity) {
        StringJoiner effects = new StringJoiner("、", "（", "）").setEmptyValue("");
        if (item.getHealHp() > 0) {
            effects.add("HP " + item.getHealHp() + "回復");
        }
        if (item.getBonusHp() > 0) {
            effects.add("最大HP +" + item.getBonusHp());
        }
        if (item.getBonusAtk() > 0) {
            effects.add("攻撃力 +" + item.getBonusAtk());
        }
        if (item.getBonusDef() > 0) {
            effects.add("防御力 +" + item.getBonusDef());
        }
        System.out.printf("%d %s ×%d%s%n", item.getId(), item.getName(), quantity, effects);
    }
}
