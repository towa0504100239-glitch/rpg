package rpg.model;

import rpg.enums.PlayerStatus;

public class Player extends Character {
    private static final int FLOOR_HP_BONUS = 20;
    private static final int FLOOR_STAT_BONUS = 5;
    private static final int DEFEAT_ATTACK_BONUS = 2;

    private final int id;
    private final Job job;
    private int floor;
    private int progress;
    private int killCount;
    private PlayerStatus status;
    private final Inventory inventory;

    public Player(int id, String name, Job job) {
        this(id, name, job, job.getBaseHp(), job.getBaseHp(), job.getBaseAtk(), job.getBaseDef(),
            1, 0, 0, PlayerStatus.PLAYING, new Inventory());
    }

    public Player(int id, String name, Job job, int hp, int maxHp, int atk, int def,
        int floor, int progress, int killCount, PlayerStatus status, Inventory inventory) {
        super(name, hp, maxHp, atk, def);
        this.id = id;
        this.job = job;
        this.floor = floor;
        this.progress = progress;
        this.killCount = killCount;
        this.status = status;
        this.inventory = inventory;
    }

    public void advance() {
        progress++;
    }

    public void nextFloor() {
        floor++;
        progress = 0;
        increaseMaxHp(FLOOR_HP_BONUS);
        increaseAtk(FLOOR_STAT_BONUS);
        increaseDef(FLOOR_STAT_BONUS);
        heal(getMaxHp());
    }

    public void onMonsterDefeated() {
        killCount++;
        increaseAtk(DEFEAT_ATTACK_BONUS);
    }

    public void clearGame() {
        status = PlayerStatus.CLEARED;
    }

    public void gameOver() {
        status = PlayerStatus.GAME_OVER;
    }

    public int getId() {
        return id;
    }

    public Job getJob() {
        return job;
    }

    public int getFloor() {
        return floor;
    }

    public int getProgress() {
        return progress;
    }

    public int getKillCount() {
        return killCount;
    }

    public PlayerStatus getStatus() {
        return status;
    }

    public Inventory getInventory() {
        return inventory;
    }
}
