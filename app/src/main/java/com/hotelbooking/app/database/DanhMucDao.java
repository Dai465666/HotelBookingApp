package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.DanhMuc;

import java.util.ArrayList;
import java.util.List;

public class DanhMucDao {
    private final DatabaseHelper dbHelper;

    public DanhMucDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<DanhMuc> layTatCaDanhMuc() {
        List<DanhMuc> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_DANH_MUC + " ORDER BY MaDM ASC";
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                DanhMuc dm = new DanhMuc();
                dm.setMaDM(cursor.getInt(cursor.getColumnIndexOrThrow("MaDM")));
                dm.setTenDM(cursor.getString(cursor.getColumnIndexOrThrow("TenDM")));
                dm.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow("MoTa")));
                danhSach.add(dm);
            }
        }
        return danhSach;
    }

    public DanhMuc layDanhMucTheoMa(int maDM) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_DANH_MUC + " WHERE MaDM = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDM)})) {
            if (cursor.moveToFirst()) {
                DanhMuc dm = new DanhMuc();
                dm.setMaDM(cursor.getInt(cursor.getColumnIndexOrThrow("MaDM")));
                dm.setTenDM(cursor.getString(cursor.getColumnIndexOrThrow("TenDM")));
                dm.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow("MoTa")));
                return dm;
            }
        }
        return null;
    }

    public long themDanhMuc(DanhMuc danhMuc) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TenDM", danhMuc.getTenDM());
        values.put("MoTa", danhMuc.getMoTa());
        return db.insert(DatabaseHelper.TABLE_DANH_MUC, null, values);
    }

    public boolean suaDanhMuc(DanhMuc danhMuc) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TenDM", danhMuc.getTenDM());
        values.put("MoTa", danhMuc.getMoTa());
        int rows = db.update(DatabaseHelper.TABLE_DANH_MUC, values,
                "MaDM = ?", new String[]{String.valueOf(danhMuc.getMaDM())});
        return rows > 0;
    }

    public boolean xoaDanhMuc(int maDM) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(DatabaseHelper.TABLE_DANH_MUC,
                    "MaDM = ?", new String[]{String.valueOf(maDM)});
            return rows > 0;
        } catch (Exception e) {
            // Đang có phòng tham chiếu khóa ngoại tới DanhMuc này (ON DELETE RESTRICT)
            return false;
        }
    }
}

