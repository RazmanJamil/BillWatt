package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context) {
        super(context, "bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bill (id INTEGER PRIMARY KEY AUTOINCREMENT, month INTEGER, "
                + "unit INTEGER, rebate INTEGER, total REAL, final_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bill");
        onCreate(db);
    }

    // Insert when id is 0, otherwise update
    public boolean save(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month", b.month);
        v.put("unit", b.unit);
        v.put("rebate", b.rebate);
        v.put("total", b.total);
        v.put("final_cost", b.finalCost);
        if (b.id == 0) {
            b.id = getWritableDatabase().insert("bill", null, v);
            if (b.id == -1) {
                b.id = 0;
                return false;
            }
            return true;
        }
        return getWritableDatabase().update("bill", v, "id=?", new String[]{String.valueOf(b.id)}) > 0;
    }

    public List<Bill> getAll() {
        return query(null, null);
    }

    public Bill get(long id) {
        List<Bill> list = query("id=?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public void delete(long id) {
        getWritableDatabase().delete("bill", "id=?", new String[]{String.valueOf(id)});
    }

    private List<Bill> query(String where, String[] args) {
        List<Bill> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("bill", null, where, args, null, null, "month, id")) {
            while (c.moveToNext()) {
                Bill b = new Bill();
                b.id = c.getLong(0);
                b.month = c.getInt(1);
                b.unit = c.getInt(2);
                b.rebate = c.getInt(3);
                b.total = c.getDouble(4);
                b.finalCost = c.getDouble(5);
                list.add(b);
            }
        }
        return list;
    }
}
