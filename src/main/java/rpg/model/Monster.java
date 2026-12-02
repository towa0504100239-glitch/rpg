package rpg.model;

import rpg.enums.MonsterType;

public class Monster extends Character {
    private int id;
    private MonsterType type;

    public Monster(int id, String name, int baseHp, int baseAtk, int baseDef, MonsterType type, int floor) {
        this(id, name, baseHp + (floor - 1) * 20, baseAtk + (floor - 1) * 5, baseDef, type);
    }

    private Monster(int id, String name, int maxHp, int atk, int def, MonsterType type) {
        super(name, maxHp, maxHp, atk, def);
        this.id = id;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public MonsterType getType() {
        return type;
    }

    public boolean isBoss() {
        return type == MonsterType.BOSS;
    }

    public boolean isMimic() {
        return type == MonsterType.MIMIC;
    }
}
