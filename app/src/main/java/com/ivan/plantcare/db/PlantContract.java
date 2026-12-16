package com.ivan.plantcare.db;

public class PlantContract {
    private PlantContract() {}
    public static final class PlantEntry {
        public static final String TABLE_NAME = "plants";
        public static final String COL_ID = "id";
        public static final String COL_NAME = "name";
        public static final String COL_LOCATION = "location";
        public static final String COL_INTERVAL = "watering_interval_days";
        public static final String COL_LAST_WATERED = "last_watered_at";

        public static final String SQL_CREATE_TABLE =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_NAME + " TEXT NOT NULL, " +
                        COL_LOCATION + " TEXT NOT NULL, " +
                        COL_INTERVAL + " INTEGER NOT NULL, " +
                        COL_LAST_WATERED + " INTEGER NOT NULL" +
                        ")";

        public static final String SQL_DROP_TABLE =
                "DROP TABLE IF EXISTS " + TABLE_NAME;
    }

    public static final class CareLogEntry {
        public static final String TABLE_NAME = "care_logs";
        public static final String COL_ID = "id";
        public static final String COL_PLANT_ID = "plant_id";
        public static final String COL_ACTION = "action_type";
        public static final String COL_NOTE = "note";
        public static final String COL_CREATED_AT = "created_at";

        public static final String SQL_CREATE_TABLE =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_PLANT_ID + " INTEGER NOT NULL, " +
                        COL_ACTION + " TEXT NOT NULL, " +
                        COL_NOTE + " TEXT, " +
                        COL_CREATED_AT + " INTEGER NOT NULL, " +
                        "FOREIGN KEY(" + COL_PLANT_ID + ") REFERENCES " +
                        PlantEntry.TABLE_NAME + "(" + PlantEntry.COL_ID + ") ON DELETE CASCADE" +
                        ")";

        public static final String SQL_DROP_TABLE =
                "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
}
