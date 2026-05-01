package com.example.predictpay;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PredictPay.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_EXPENSES = "expenses";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_EXPENSES + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, AMOUNT REAL, DESCRIPTION TEXT, CATEGORY TEXT, DATE INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        onCreate(db);
    }

    // 1. Add Expense
    public boolean addExpense(double amount, String description, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("AMOUNT", amount);
        contentValues.put("DESCRIPTION", description);
        contentValues.put("CATEGORY", category);
        contentValues.put("DATE", System.currentTimeMillis()); // Store current time
        long result = db.insert(TABLE_EXPENSES, null, contentValues);
        return result != -1;
    }

    // 2. Get Total Spent of this Month (For Prediction)
    public double getTotalSpentThisMonth() {
        SQLiteDatabase db = this.getReadableDatabase();
        double total = 0;

        // Get start of the month in milliseconds
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        long startOfMonth = calendar.getTimeInMillis();

        Cursor cursor = db.rawQuery("SELECT SUM(AMOUNT) FROM " + TABLE_EXPENSES + " WHERE DATE >= ?", new String[]{String.valueOf(startOfMonth)});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 3. Get Data for Pie Chart
    public Map<String, Float> getCategoryTotals() {
        Map<String, Float> results = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT CATEGORY, SUM(AMOUNT) FROM " + TABLE_EXPENSES + " GROUP BY CATEGORY", null);

        if (cursor.moveToFirst()) {
            do {
                String category = cursor.getString(0);
                float total = cursor.getFloat(1);
                results.put(category, total);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return results;
    }

    // 4. Get Fixed Expenses (Only "Bills")
    public double getFixedSpentThisMonth() {
        SQLiteDatabase db = this.getReadableDatabase();
        double total = 0;

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        long startOfMonth = calendar.getTimeInMillis();

        Cursor cursor = db.rawQuery("SELECT SUM(AMOUNT) FROM " + TABLE_EXPENSES + " WHERE DATE >= ? AND CATEGORY = ?", new String[]{String.valueOf(startOfMonth), "Bills"});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 5. Get Variable Expenses
    public double getVariableSpentThisMonth() {
        SQLiteDatabase db = this.getReadableDatabase();
        double total = 0;

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        long startOfMonth = calendar.getTimeInMillis();

        Cursor cursor = db.rawQuery("SELECT SUM(AMOUNT) FROM " + TABLE_EXPENSES + " WHERE DATE >= ? AND CATEGORY != ?", new String[]{String.valueOf(startOfMonth), "Bills"});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 6. Get Last Month's Fixed Expenses
    public double getLastMonthFixedSpent() {
        SQLiteDatabase db = this.getReadableDatabase();
        double total = 0;

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startOfCurrentMonth = calendar.getTimeInMillis();

        calendar.add(Calendar.MONTH, -1);
        long startOfLastMonth = calendar.getTimeInMillis();

        Cursor cursor = db.rawQuery("SELECT SUM(AMOUNT) FROM " + TABLE_EXPENSES + " WHERE DATE >= ? AND DATE < ? AND CATEGORY = ?", new String[]{String.valueOf(startOfLastMonth), String.valueOf(startOfCurrentMonth), "Bills"});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 7. Clear All Expenses (Start New Month)
    public void clearAllExpenses() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_EXPENSES);
        db.close();
    }
}