package rpg.model;

public abstract class Character {
    private final String name;
    private int hp;
    private int maxHp;
    private int atk;
    private int def;

    protected Character(String name, int hp, int maxHp, int atk, int def) {
        this.name = name;
        this.maxHp = Math.max(0, maxHp);
        this.hp = Math.clamp(hp, 0, this.maxHp);
        this.atk = atk;
        this.def = def;
    }

    public void takeDamage(int damage) {
        hp -= Math.clamp(damage, 0, hp);
    }

    public void heal(int amount) {
        hp += Math.clamp(amount, 0, maxHp - hp);
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void increaseMaxHp(int amount) {
        int increase = Math.clamp(amount, 0, Integer.MAX_VALUE - maxHp);
        maxHp += increase;
        hp += increase;
    }

    public void increaseAtk(int amount) {
        atk = Math.clamp((long) atk + Math.max(0, amount), Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public void increaseDef(int amount) {
        def = Math.clamp((long) def + Math.max(0, amount), Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getAtk() {
        return atk;
    }

    public int getDef() {
        return def;
    }
}
