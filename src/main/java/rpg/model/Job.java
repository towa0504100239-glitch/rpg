package rpg.model;

public class Job {
    private final int id;
    private final String name;
    private final int baseHp;
    private final int baseAtk;
    private final int baseDef;

    public Job(int id, String name, int baseHp, int baseAtk, int baseDef) {
        this.id = id;
        this.name = name;
        this.baseHp = baseHp;
        this.baseAtk = baseAtk;
        this.baseDef = baseDef;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBaseHp() {
        return baseHp;
    }

    public int getBaseAtk() {
        return baseAtk;
    }

    public int getBaseDef() {
        return baseDef;
    }
}
