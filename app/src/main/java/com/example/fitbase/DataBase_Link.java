package com.example.fitbase;
//Importing all the necessary libraries
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import androidx.annotation.Nullable;

public class DataBase_Link extends SQLiteOpenHelper {
    //Variables for the database are declared here
    private static final String name = "FitBase.db";
    private static final int version = 4;//version of the database
    //Variables for the Login and signup pages
    private static final String table = "UserInfo";
    private static String ID = "ID";

    private static String FullName = "FullName";
    private static String Password = "Password";
    private static String Email = "Email";
    private static String Age = "Age";
    private static String Height = "Height";

    // Variables declared for the Water Reminder
    private static String waterTable = "WaterReminder";
    private static String reminderID = "ID";
    private static String interval = "Interval";
    private static String isEnabled = "Enabled";

    //Variables for the Medication Reminder
    private static String medTable = "MedicationReminder";
    private static String medReminderID = "ID";
    private static String medInterval = "Interval";
    private static String medEnabled = "Enabled";
    private static String medName = "MedicationName";

    //Variables for Step Counter
    private static final String STEP_TABLE = "StepCounter";
    private static final String STEP_ID = "ID";
    private static final String STEPS_WALKED = "StepsWalked";
    private static final String STEP_GOAL = "StepGoal";
    private static final String Distance_KM = "Distance";

//Constructor for the database
    public DataBase_Link(@Nullable Context context) {
        super(context, name, null, version);
    }
//this is the onCreate method for the database that create all the tables in the database
    @Override
    public void onCreate(SQLiteDatabase sqlitedb) {
        //using the log to check if the database is created
        Log.d("Database", "Creating all tables...");
        // Create User information table
        String query = "CREATE TABLE " + table + " (" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + FullName + " TEXT, "
                + Password + " TEXT, "
                + Email + " TEXT UNIQUE, "
                + Age + " INTEGER, "
                + Height + " REAL)";
        sqlitedb.execSQL(query);
        // Create Water break reminder table
        String waterQuery = "CREATE TABLE " + waterTable + " (" +
                reminderID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                interval + " INTEGER, " +
                isEnabled + " INTEGER)";
        sqlitedb.execSQL(waterQuery);
        // Create StepCounter table
        String stepQuery = "CREATE TABLE IF NOT EXISTS " + STEP_TABLE + " (" +
                STEP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                STEP_GOAL + " INTEGER, " +
                STEPS_WALKED + " INTEGER, " +
                Distance_KM + " REAL)";
        sqlitedb.execSQL(stepQuery);
        // Create Medication reminder table
        String medQuery = "CREATE TABLE " + medTable + " (" +
                medReminderID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                medInterval + " INTEGER, " +
                medName + " TEXT, " +
                medEnabled + " INTEGER)";
        sqlitedb.execSQL(medQuery);
        //log to check if the tables are created
        Log.d("Database", "All tables created.");
    }
    @Override
    //this is the onUpgrade method for the database that drop all the tables in the database and calls the onCreate to create all the tables again
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + table);
        db.execSQL("DROP TABLE IF EXISTS " + waterTable);
        db.execSQL("DROP TABLE IF EXISTS " + medTable);
        db.execSQL("DROP TABLE IF EXISTS " + STEP_TABLE);
        onCreate(db);
    }

    // All the Methods for the Login and signup pages

    //method for adding the user to the database
    public void addUser(UserInfo user){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FullName,user.getFullName());
        values.put(Password,user.getPassword());
        values.put(Email,user.getEmail());
        values.put(Age,user.getAge());
        values.put(Height,user.getHeight());
        db.insert(table,null,values);
        db.close();
    }
    //checking if the email is already in the database
    public Boolean EmailChecker(String email){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM "+table+" WHERE Email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }
    //this method helps in checking if the email and password are correct according to the database
    public Boolean LoginChecker(String Email, String Password){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM "+table+"  WHERE Email = ? AND Password = ?",new String[]{Email,Password});
        if (cursor.getCount()>0){
            cursor.close();
            db.close();
            return true;
        }else{
            cursor.close();
            db.close();
            return false;
        }
    }
    //method for getting the height from the database
    public double getHeight(String Email){
        double height = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT Height FROM " + table + " WHERE Email = ?", new String[]{Email});
        if(cursor.moveToFirst()){
            height = cursor.getDouble(cursor.getColumnIndexOrThrow(Height));
            cursor.close();
            db.close();
        }
       return height ;
    }
    //getting the name from the database
    public String getName(String Email){
        String name = "";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT FullName FROM " + table + " WHERE Email = ?", new String[]{Email});
        if(cursor.moveToFirst()){
            name = cursor.getString(cursor.getColumnIndexOrThrow(FullName));
            cursor.close();
            db.close();
        }
        return name ;
    }

    // All the Methods for the Water break reminder feature

    // Save the water reminder
    public void saveWaterReminder(int intervalHours, boolean enabled) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(waterTable, null, null); // clears the old data
        ContentValues values = new ContentValues();
        values.put(interval, intervalHours);
        values.put(isEnabled, enabled ? 1 : 0);
        db.insert(waterTable, null, values);
        db.close();
    }

    // Getters to retrieve the data from the database
    public int getWaterInterval() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + interval + " FROM " + waterTable + " LIMIT 1", null);
        int value = 0;
        if (cursor.moveToFirst()) {
            value = cursor.getInt(cursor.getColumnIndexOrThrow(interval));
        }
        cursor.close();
        db.close();
        return value;
    }

    // Getters to retrieve the data from the database for the water reminder and check if it is enabled or not
    public boolean isWaterReminderEnabled() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + isEnabled + " FROM " + waterTable + " LIMIT 1", null);
        boolean enabled = false;
        if (cursor.moveToFirst()) {
            enabled = cursor.getInt(cursor.getColumnIndexOrThrow(isEnabled)) == 1;
        }
        cursor.close();
        db.close();
        return enabled;
    }

    // All the Methods for the medication reminder feature

    // Save the medication reminder in the database
    public void saveMedicationReminder(int intervalHours, String name, boolean enabled) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(medTable, null, null); // clear old
        ContentValues values = new ContentValues();
        values.put(medInterval, intervalHours);
        values.put(medName, name);
        values.put(medEnabled, enabled ? 1 : 0);
        db.insert(medTable, null, values);
        db.close();
    }

    // Getters to retrieve the data from the database that gets the interval of the medication
    public int getMedicationInterval() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + medInterval + " FROM " + medTable + " LIMIT 1", null);
        int value = 0;
        if (cursor.moveToFirst()) {
            value = cursor.getInt(cursor.getColumnIndexOrThrow(medInterval));
        }
        cursor.close();
        db.close();
        return value;
    }

    // Getters to retrieve the data from the database that gets the name of the medication
    public String getMedicationName() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + medName + " FROM " + medTable + " LIMIT 1", null);
        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(cursor.getColumnIndexOrThrow(medName));
        }
        cursor.close();
        db.close();
        return name;
    }

    // Getters to retrieve the data from the database that check if the medication is enabled or not
    public boolean isMedicationReminderEnabled() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + medEnabled + " FROM " + medTable + " LIMIT 1", null);
        boolean enabled = false;
        if (cursor.moveToFirst()) {
            enabled = cursor.getInt(cursor.getColumnIndexOrThrow(medEnabled)) == 1;
        }
        cursor.close();
        db.close();
        return enabled;
    }

    //All Methods for the Step Counter

    // Save steps walked
    public void saveStepWalked(int stepsWalked) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete old data
        ContentValues values = new ContentValues();
        values.put(STEPS_WALKED, stepsWalked);

        // Check if data already exists
        Cursor cursor = db.rawQuery("SELECT * FROM " + STEP_TABLE + " WHERE " + STEP_ID + " = 1", null);
        if (cursor.getCount() > 0) {
            db.update(STEP_TABLE, values, STEP_ID + " = ?", new String[]{"1"});
        } else {
            db.insert(STEP_TABLE, null, values);
        }
        cursor.close();
        db.close();
    }

    // Save step goal
    public void saveStepGoal(int goal) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(STEP_GOAL, goal);

        // Check if data already exists
        Cursor cursor = db.rawQuery("SELECT * FROM " + STEP_TABLE + " LIMIT 1", null);
        if (cursor.getCount() > 0) {
            db.update(STEP_TABLE, values, null, null);
        } else {
            db.insert(STEP_TABLE, null, values);
        }

        cursor.close();
        db.close();
    }
//Save distance
public void saveDistance(float distance) {
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(Distance_KM, distance); // Store as float/real value

    Cursor cursor = db.rawQuery("SELECT * FROM " + STEP_TABLE + " WHERE " + STEP_ID + " = 1", null);
    if (cursor.getCount() > 0) {
        db.update(STEP_TABLE, values, STEP_ID + " = ?", new String[]{"1"});
    } else {
        db.insert(STEP_TABLE, null, values);
    }
    cursor.close();
    db.close();
}

    // method to reset steps
    public void resetSteps() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(STEPS_WALKED, 0);

        Cursor cursor = db.rawQuery("SELECT * FROM " + STEP_TABLE + " LIMIT 1", null);
        if (cursor.getCount() > 0) {
            db.update(STEP_TABLE, values, null, null);
        } else {
            db.insert(STEP_TABLE, null, values);
        }

        cursor.close();
        db.close();
    }
    // Get current steps walked
    public int getStepsWalked() {
        SQLiteDatabase db = this.getReadableDatabase();
        int steps = 0;
        Cursor cursor = db.rawQuery("SELECT " + STEPS_WALKED + " FROM " + STEP_TABLE + " LIMIT 1", null);
        if (cursor.moveToFirst()) {
            steps = cursor.getInt(cursor.getColumnIndexOrThrow(STEPS_WALKED));
        }
        cursor.close();
        db.close();
        return steps;
    }

    // Get current step goal
    public int getStepGoal() {
        SQLiteDatabase db = this.getReadableDatabase();
        int goal = 0;
        Cursor cursor = db.rawQuery("SELECT " + STEP_GOAL + " FROM " + STEP_TABLE + " LIMIT 1", null);
        if (cursor.moveToFirst()) {
            goal = cursor.getInt(cursor.getColumnIndexOrThrow(STEP_GOAL));
        }
        cursor.close();
        db.close();
        return goal;
    }

    // Get current step Distance
    public float getDistance() {
        SQLiteDatabase db = this.getReadableDatabase();
        float distance = 0;
        Cursor cursor = db.rawQuery("SELECT " + Distance_KM + " FROM " + STEP_TABLE + " LIMIT 1", null);
        if (cursor.moveToFirst()) {
            distance = cursor.getFloat(cursor.getColumnIndexOrThrow(Distance_KM));
        }
        cursor.close();
        db.close();
        return distance;
    }

}
