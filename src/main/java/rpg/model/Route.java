package rpg.model;

import rpg.enums.EventType;

public class Route {
    private final int id;
    private final int playerId;
    private final int direction;
    private final EventType eventType;
    private final Integer monsterId;
    private final Integer itemId;

    public Route(int id, int playerId, int direction, EventType eventType, Integer monsterId, Integer itemId) {
        this.id = id;
        this.playerId = playerId;
        this.direction = direction;
        this.eventType = eventType;
        this.monsterId = monsterId;
        this.itemId = itemId;
    }

    public boolean isMimic() {
        return eventType == EventType.CHEST && monsterId != null;
    }

    public int getId() {
        return id;
    }

    public int getPlayerId() {
        return playerId;
    }

    public int getDirection() {
        return direction;
    }

    public EventType getEventType() {
        return eventType;
    }

    public Integer getMonsterId() {
        return monsterId;
    }

    public Integer getItemId() {
        return itemId;
    }
}
