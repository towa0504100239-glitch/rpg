package rpg.model;

import rpg.enums.Rarity;

public class Item {
    private final int id;
    private final String name;
    private final Rarity rarity;
    private final int healHp;
    private final int bonusHp;
    private final int bonusAtk;
    private final int bonusDef;
    private final double dropRate;

    public Item(int id, String name, Rarity rarity, int healHp, int bonusHp, int bonusAtk,
        int bonusDef, double dropRate) {
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.healHp = healHp;
        this.bonusHp = bonusHp;
        this.bonusAtk = bonusAtk;
        this.bonusDef = bonusDef;
        this.dropRate = dropRate;
    }

    public void applyEffect(Player player) {
        player.increaseMaxHp(bonusHp);
        player.increaseAtk(bonusAtk);
        player.increaseDef(bonusDef);
        player.heal(healHp);
    }

    public boolean hasHint() {
        return switch (rarity) {
            case COMMON, UNCOMMON -> false;
            case RARE, EPIC, LEGENDARY -> true;
        };
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public int getHealHp() {
        return healHp;
    }

    public int getBonusHp() {
        return bonusHp;
    }

    public int getBonusAtk() {
        return bonusAtk;
    }

    public int getBonusDef() {
        return bonusDef;
    }

    public double getDropRate() {
        return dropRate;
    }
}
