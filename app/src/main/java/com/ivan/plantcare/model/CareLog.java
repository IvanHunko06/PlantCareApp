package com.ivan.plantcare.model;

public class CareLog {
    private final int id;
    private final int plantId;
    private final String actionType;
    private final String note;
    private final long createdAt;

    public CareLog(int id, int plantId, String actionType, String note, long createdAt) {
        this.id = id;
        this.plantId = plantId;
        this.actionType = actionType;
        this.note = note;
        this.createdAt = createdAt;
    }

    public CareLog(int plantId, String actionType, String note, long createdAt) {
        this(0, plantId, actionType, note, createdAt);
    }

    public int getId() { return id; }
    public int getPlantId() { return plantId; }
    public String getActionType() { return actionType; }
    public String getNote() { return note; }
    public long getCreatedAt() { return createdAt; }
}
