package com.example.emax;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;
import java.util.ArrayList;


public class DataBaseHelper extends SQLiteOpenHelper {
    public static final String TASK_TABLE = "TASK_TABLE";
    public static final String DAILY_TASK_TABLE = "DAILY_TASK_TABLE";
    public static final String COLUMN_TASK_NAME = "TASK_NAME";
    public static final String COLUMN_TASK_TIMESTAMP = "TASK_TIMESTAMP";
    public static final String COLUMN_TASK_URGENCYDEGREE = "TASK_URGENCYDEGREE";
    public static final String COLUMN_TASK_IMPORTANCEDEGREE = "TASK_IMPORTANCEDEGREE";
    public static final String COLUMN_TASK_PRIORITY = "TASK_PRIORITY";
    public static final String COLUMN_TASK_LIFE = "TASK_LIFE";

    public DataBaseHelper(@Nullable Context context) {
        super(context, "task.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableStatement = "CREATE TABLE " + TASK_TABLE
                + "(" + COLUMN_TASK_NAME + " TEXT, "
                + COLUMN_TASK_TIMESTAMP + " LONG PRIMARY KEY, "
                + COLUMN_TASK_URGENCYDEGREE + " INT, "
                + COLUMN_TASK_IMPORTANCEDEGREE + " INT, "
                + COLUMN_TASK_PRIORITY + " INT, "
                + COLUMN_TASK_LIFE + " BOOLEAN)";
        db.execSQL(createTableStatement);

        String createDailyTaskTableStatement = "CREATE TABLE " + DAILY_TASK_TABLE
                + "(" + COLUMN_TASK_NAME + " TEXT, "
                + COLUMN_TASK_TIMESTAMP + " LONG PRIMARY KEY, "
                + COLUMN_TASK_URGENCYDEGREE + " INT, "
                + COLUMN_TASK_IMPORTANCEDEGREE + " INT, "
                + COLUMN_TASK_PRIORITY + " INT)";
        db.execSQL(createDailyTaskTableStatement);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
    }

//000000000000000000000000000000000000000000000000000000000000000000000000000000

    public boolean dbAddNewTask(Task task){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TASK_NAME,task.taskName);
        cv.put(COLUMN_TASK_TIMESTAMP,task.timestamp);
        cv.put(COLUMN_TASK_URGENCYDEGREE,task.urgencyDegree);
        cv.put(COLUMN_TASK_IMPORTANCEDEGREE,task.importanceDegree);
        cv.put(COLUMN_TASK_PRIORITY,task.priority);
        cv.put(COLUMN_TASK_LIFE,true);
        long insert = db.insert(TASK_TABLE, null, cv);
        return insert != -1;
    }

    public boolean dbAddToDaily(Task task){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TASK_NAME,task.taskName);
        cv.put(COLUMN_TASK_TIMESTAMP,task.timestamp);
        cv.put(COLUMN_TASK_URGENCYDEGREE,task.urgencyDegree);
        cv.put(COLUMN_TASK_IMPORTANCEDEGREE,task.importanceDegree);
        cv.put(COLUMN_TASK_PRIORITY,task.priority);
        long insert = db.insert(DAILY_TASK_TABLE, null, cv);
        return insert != -1;
    }

    public boolean dbRemoveFromDaily(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_TASK_TIMESTAMP + " = ?";
        String[] whereArgs = { String.valueOf(task.timestamp) };

        int deletedRows = db.delete(DAILY_TASK_TABLE, whereClause, whereArgs);

        return deletedRows > 0;
    }

    public boolean dbAutoAdd() {
        SQLiteDatabase db = this.getWritableDatabase();

        String selectStatement = "SELECT * FROM " + DAILY_TASK_TABLE;
        Cursor cursor = db.rawQuery(selectStatement, null);

        try {
            db.beginTransaction();

            if (cursor.moveToFirst()) {
                do {
                    String taskName = cursor.getString(0);
                    long taskTimestamp = System.currentTimeMillis();
                    int urgencyDegree = cursor.getInt(2);
                    int importanceDegree = cursor.getInt(3);
                    int priority = cursor.getInt(4);

                    ContentValues values = new ContentValues();
                    values.put(COLUMN_TASK_NAME, taskName);
                    values.put(COLUMN_TASK_TIMESTAMP, taskTimestamp);
                    values.put(COLUMN_TASK_URGENCYDEGREE, urgencyDegree);
                    values.put(COLUMN_TASK_IMPORTANCEDEGREE, importanceDegree);
                    values.put(COLUMN_TASK_PRIORITY, priority);
                    values.put(COLUMN_TASK_LIFE, true);

                    long result = db.insert(TASK_TABLE, null, values);
                    if (result == -1) {
                        Log.e("dbAutoAdd", "Error inserting task: " + taskName);
                    }
                } while (cursor.moveToNext());
            }

            db.setTransactionSuccessful();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            Log.e("dbAutoAdd", "Error executing SQL statement: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
            cursor.close();
        }
    }

    public boolean dbUpdate(String newTaskName, long timestamp, int urgencyDegree, int importanceDegree) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TASK_NAME, newTaskName);
        cv.put(COLUMN_TASK_URGENCYDEGREE, urgencyDegree);
        cv.put(COLUMN_TASK_IMPORTANCEDEGREE, importanceDegree);

        int rowsAffected = db.update(TASK_TABLE, cv, COLUMN_TASK_TIMESTAMP + " = ?", new String[]{String.valueOf(timestamp)});
        db.close();
        return rowsAffected > 0;
    }

    public boolean dbComplete(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_LIFE, false); // Assuming 0 represents false for the LIFE column
        int rowsAffected = db.update(TASK_TABLE, values, COLUMN_TASK_TIMESTAMP + " = ?", new String[]{String.valueOf(task.timestamp)});
        return rowsAffected > 0;
    }

    public ArrayList<Task> dbGetAlive(){
        ArrayList<Task> returnList = new ArrayList<Task>();

        String queryString = "SELECT * FROM " + TASK_TABLE
                + " WHERE " + COLUMN_TASK_LIFE + " = 1 " +
                "ORDER BY "
                + COLUMN_TASK_PRIORITY + " DESC, "
                + COLUMN_TASK_TIMESTAMP + " ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(queryString,null);
        if(cursor.moveToFirst()){
            do {
                String taskName = cursor.getString(0);
                long timestamp = cursor.getLong(1);
                int urgencyDegree = cursor.getInt(2);
                int importanceDegree = cursor.getInt(3);


                Task newTask = new Task(taskName, timestamp, urgencyDegree, importanceDegree);
                returnList.add(newTask);
            }while(cursor.moveToNext());
        }else{
            //Fail, do nothing.
        }

        cursor.close();
        db.close();
        return returnList;
    }

    public ArrayList<Task> dbGetDaily(){
        ArrayList<Task> returnList = new ArrayList<Task>();

        String queryString = "SELECT * FROM " + DAILY_TASK_TABLE + " ORDER BY "
                + COLUMN_TASK_TIMESTAMP + " DESC ";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(queryString,null);
        if(cursor.moveToFirst()){
            do {
                String taskName = cursor.getString(0);
                long timestamp = cursor.getLong(1);
                int urgencyDegree = cursor.getInt(2);
                int importanceDegree = cursor.getInt(3);

                Task newTask = new Task(taskName, timestamp, urgencyDegree, importanceDegree);
                returnList.add(newTask);
            }while(cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return returnList;

    }

    public ArrayList<Task> dbGetCompleted() {
        ArrayList<Task> returnList = new ArrayList<>();

        String queryString = "SELECT * FROM " + TASK_TABLE +
                " WHERE " + COLUMN_TASK_LIFE + " = 0 ";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(queryString, null);
        if (cursor.moveToFirst()) {
            do {
                String taskName = cursor.getString(0);
                long timestamp = cursor.getLong(1);
                int urgencyDegree = cursor.getInt(2);
                int importanceDegree = cursor.getInt(3);

                Task newTask = new Task(taskName, timestamp, urgencyDegree, importanceDegree);
                returnList.add(newTask);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return returnList;
    }

    public ArrayList<Task> dbGetAll(){
        ArrayList<Task> returnList = new ArrayList<Task>();

        String queryString = "SELECT * FROM " + TASK_TABLE
                + " ORDER BY "
                + COLUMN_TASK_TIMESTAMP + " ASC ";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(queryString,null);
        if(cursor.moveToFirst()){
            do {
                String taskName = cursor.getString(0);
                long timestamp = cursor.getLong(1);
                int urgencyDegree = cursor.getInt(2);
                int importanceDegree = cursor.getInt(3);

                Task newTask = new Task(taskName, timestamp, urgencyDegree, importanceDegree);
                returnList.add(newTask);
            }while(cursor.moveToNext());
        }else{
            //Fail, do nothing.
        }

        cursor.close();
        db.close();
        return returnList;
    }

    public boolean dbDeleteAll() {
        SQLiteDatabase db = this.getWritableDatabase();
        String queryString = "DELETE FROM " + TASK_TABLE;
        Cursor cursor = db.rawQuery(queryString, null);
        int rowsDeleted = cursor.getCount();
        cursor.close();
        return rowsDeleted > 0;
    }



}

