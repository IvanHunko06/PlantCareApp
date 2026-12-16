package com.ivan.plantcare.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ivan.plantcare.model.Plant;
import static com.ivan.plantcare.db.PlantContract.PlantEntry.*;

import java.util.ArrayList;
import java.util.List;

public class PlantDao {
    private final DbHelper dbHelper;
    public PlantDao(Context context) {
        this.dbHelper = DbHelper.getInstance(context);
    }

    public long insert(Plant plant) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COL_NAME, plant.getName());
        cv.put(COL_LOCATION, plant.getLocation());
        cv.put(COL_INTERVAL, plant.getWateringIntervalDays());
        cv.put(COL_LAST_WATERED, plant.getLastWateredAt());
        return db.insert(TABLE_NAME, null, cv);
    }

    public Plant getById(int id){
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        Plant plant = null;
        if (cursor.moveToFirst()) {
            plant = mapCursorToPlant(cursor);
        }
        cursor.close();
        return plant;
    }

    public List<Plant> getAll() {
        List<Plant> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_NAME +
                " ORDER BY (" + COL_LAST_WATERED + " + " +
                COL_INTERVAL + " * 86400000) ASC";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(mapCursorToPlant(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void updateLastWatered(int plantId, long timestamp) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_LAST_WATERED, timestamp);
        db.update(TABLE_NAME, cv, COL_ID + " = ?", new String[]{String.valueOf(plantId)});
    }
    public void delete(int plantId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(plantId)});
    }

    public int update(Plant plant) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, plant.getName());
        cv.put(COL_LOCATION, plant.getLocation());
        cv.put(COL_INTERVAL, plant.getWateringIntervalDays());

        return db.update(
                TABLE_NAME,
                cv,
                PlantContract.PlantEntry.COL_ID + " = ?",
                new String[]{String.valueOf(plant.getId())}
        );
    }

    private Plant mapCursorToPlant(Cursor cursor) {
        return new Plant(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_INTERVAL)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_LAST_WATERED))
        );
    }
}
