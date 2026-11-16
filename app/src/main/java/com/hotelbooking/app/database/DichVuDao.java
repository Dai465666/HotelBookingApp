package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.DichVu;

import java.util.ArrayList;
import java.util.List;

public class DichVuDao {
    private final DatabaseHelper dbHelper;

    public DichVuDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<DichVu> layTatCaDichVu() {
        List<DichVu> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_DICH_VU + " ORDER BY MaDV ASC";
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                DichVu dv = new DichVu();
                dv.setMaDV(cursor.getInt(cursor.getColumnIndexOrThrow("MaDV")));
                dv.setTenDV(cursor.getString(cursor.getColumnIndexOrThrow("TenDV")));
                dv.setDonGia(cursor.getDouble(cursor.getColumnIndexOrThrow("DonGia")));
                dv.setDonViTinh(cursor.getString(cursor.getColumnIndexOrThrow("DonViTinh")));
                dv.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow("MoTa")));
                danhSach.add(dv);
            }
        }
        return danhSach;
    }

    public DichVu layDichVuTheoMa(int maDV) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_DICH_VU + " WHERE MaDV = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDV)})) {
            if (cursor.moveToFirst()) {
                DichVu dv = new DichVu();
                dv.setMaDV(cursor.getInt(cursor.getColumnIndexOrThrow("MaDV")));
                dv.setTenDV(cursor.getString(cursor.getColumnIndexOrThrow("TenDV")));
                dv.setDonGia(cursor.getDouble(cursor.getColumnIndexOrThrow("DonGia")));
                dv.setDonViTinh(cursor.getString(cursor.getColumnIndexOrThrow("DonViTinh")));
                dv.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow("MoTa")));
                return dv;
            }
        }
        return null;
    }

    public long themDichVu(DichVu dichVu) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TenDV", dichVu.getTenDV());
        values.put("DonGia", dichVu.getDonGia());
        values.put("DonViTinh", dichVu.getDonViTinh());
        values.put("MoTa", dichVu.getMoTa());
        return db.insert(DatabaseHelper.TABLE_DICH_VU, null, values);
    }

    public boolean suaDichVu(DichVu dichVu) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TenDV", dichVu.getTenDV());
        values.put("DonGia", dichVu.getDonGia());
        values.put("DonViTinh", dichVu.getDonViTinh());
        values.put("MoTa", dichVu.getMoTa());
        int rows = db.update(DatabaseHelper.TABLE_DICH_VU, values,
                "MaDV = ?", new String[]{String.valueOf(dichVu.getMaDV())});
        return rows > 0;
    }

    public boolean xoaDichVu(int maDV) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(DatabaseHelper.TABLE_DICH_VU,
                    "MaDV = ?", new String[]{String.valueOf(maDV)});
            return rows > 0;
        } catch (Exception e) {
            return false;
        }
    }
}

