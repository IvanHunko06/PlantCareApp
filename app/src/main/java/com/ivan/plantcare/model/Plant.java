package com.ivan.plantcare.model;

import android.content.Context;

import com.ivan.plantcare.R;

import java.util.concurrent.TimeUnit;

public class Plant {
    private int id;
    private String name;
    private String location;
    private int wateringIntervalDays;
    private long lastWateredAt;

    public Plant(int id, String name, String location, int wateringIntervalDays, long lastWateredAt){
        this.id = id;
        this.name = name;
        this.location = location;
        this.wateringIntervalDays = wateringIntervalDays;
        this.lastWateredAt = lastWateredAt;
    }

    public Plant(String name, String location, int wateringIntervalDays, long lastWateredAt){
        this(0, name, location, wateringIntervalDays, lastWateredAt);
    }

    public long getDaysPassed() {
        long diffMillis = System.currentTimeMillis() - lastWateredAt;
        if (diffMillis < 0) return 0;
        return TimeUnit.MILLISECONDS.toDays(diffMillis);
    }

    public int getDaysLeft() {
        return (int) (wateringIntervalDays - getDaysPassed());
    }

    public boolean needsWatering() {
        return getDaysLeft() <= 0;
    }

    public int getMoisturePercent() {
        if (wateringIntervalDays <= 0) return 0;
        long totalIntervalMillis = TimeUnit.DAYS.toMillis(wateringIntervalDays);
        long elapsedMillis = System.currentTimeMillis() - lastWateredAt;

        if (elapsedMillis <= 0) return 100;
        if (elapsedMillis >= totalIntervalMillis) return 0;

        int percent = (int) (100 - (elapsedMillis * 100 / totalIntervalMillis));
        return Math.max(0, Math.min(100, percent));
    }
    public String getStatusText(Context context){
        int daysLeft = getDaysLeft();
        if (daysLeft > 0) {
            return context.getString(R.string.status_water_in_days, daysLeft);
        } else if (daysLeft == 0) {
            return context.getString(R.string.status_water_today);
        } else {
            return context.getString(R.string.status_overdue_days, Math.abs(daysLeft));
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    public int getWateringIntervalDays() { return wateringIntervalDays; }
    public void setWateringIntervalDays(int wateringIntervalDays) { this.wateringIntervalDays = wateringIntervalDays; }

    public long getLastWateredAt() { return lastWateredAt; }
    public void setLastWateredAt(long lastWateredAt) { this.lastWateredAt = lastWateredAt; }
}
