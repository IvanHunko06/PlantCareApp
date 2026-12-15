package com.ivan.plantcare.db;
import static com.ivan.plantcare.db.PlantContract.CareLogEntry.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ivan.plantcare.model.CareLog;

import java.util.ArrayList;
import java.util.List;

public class CareLogDao {
    private final DbHelper dbHelper;

    public CareLogDao(Context context) {
        this.dbHelper = DbHelper.getInstance(context);
    }

    public long insert(CareLog log) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PLANT_ID, log.getPlantId());
        cv.put(COL_ACTION, log.getActionType());
        cv.put(COL_NOTE, log.getNote());
        cv.put(COL_CREATED_AT, log.getCreatedAt());
        return db.insert(TABLE_NAME, null, cv);
    }

    public List<CareLog> getByPlantId(int plantId) {
        List<CareLog> logs = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                COL_PLANT_ID + " = ?",
                new String[]{String.valueOf(plantId)},
                null, null,
                COL_CREATED_AT + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                logs.add(new CareLog(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_PLANT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return logs;
    }

    public void delete(int logId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(logId)});
    }
}
