package rpg.game;

import rpg.model.Item;
import rpg.model.Player;

record ItemUseResult(int recoveredHp, int maxHpIncrease, int attackIncrease, int defenseIncrease) {
    static ItemUseResult apply(Item item, Player player) {
        int oldHp = player.getHp();
        int oldMaxHp = player.getMaxHp();
        int oldAttack = player.getAtk();
        int oldDefense = player.getDef();
        item.applyEffect(player);
        int maxHpIncrease = player.getMaxHp() - oldMaxHp;
        return new ItemUseResult(player.getHp() - oldHp - maxHpIncrease, maxHpIncrease,
            player.getAtk() - oldAttack, player.getDef() - oldDefense);
    }

    void show(Item item) {
        System.out.printf("%sを使いました。%n", item.getName());
        if (item.getHealHp() > 0) {
            System.out.printf("HPが%d回復しました。%n", recoveredHp);
        }
        if (maxHpIncrease > 0) {
            System.out.printf("最大HP +%d%n", maxHpIncrease);
        }
        if (attackIncrease > 0) {
            System.out.printf("攻撃力 +%d%n", attackIncrease);
        }
        if (defenseIncrease > 0) {
            System.out.printf("防御力 +%d%n", defenseIncrease);
        }
    }
}
