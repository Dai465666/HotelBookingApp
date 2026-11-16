package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.DanhGia;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;

public class DanhGiaDao {
    private final DatabaseHelper dbHelper;

    public DanhGiaDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long themDanhGia(DanhGia danhGia) {
        if (kiemTraDonDaDanhGia(danhGia.getMaDon())) {
            return -1;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("MaDon", danhGia.getMaDon());
        values.put("MaND", danhGia.getMaND());
        values.put("MaPhong", danhGia.getMaPhong());
        values.put("SoSao", danhGia.getSoSao());
        values.put("NoiDung", danhGia.getNoiDung());
        values.put("NgayDG", danhGia.getNgayDG() != null ? danhGia.getNgayDG() : TienIch.layNgayHienTai());
        try {
            return db.insertOrThrow(DatabaseHelper.TABLE_DANH_GIA, null, values);
        } catch (Exception e) {
            return -1;
        }
    }

    public List<DanhGia> layDanhGiaTheoPhong(int maPhong) {
        List<DanhGia> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT dg.*, nd.HoTen, p.SoPhong " +
                "FROM " + DatabaseHelper.TABLE_DANH_GIA + " dg " +
                "LEFT JOIN " + DatabaseHelper.TABLE_NGUOI_DUNG + " nd ON dg.MaND = nd.MaND " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PHONG + " p ON dg.MaPhong = p.MaPhong " +
                "WHERE dg.MaPhong = ? ORDER BY dg.MaDG DESC";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maPhong)})) {
            while (cursor.moveToNext()) {
                DanhGia dg = new DanhGia();
                dg.setMaDG(cursor.getInt(cursor.getColumnIndexOrThrow("MaDG")));
                dg.setMaDon(cursor.getInt(cursor.getColumnIndexOrThrow("MaDon")));
                dg.setMaND(cursor.getInt(cursor.getColumnIndexOrThrow("MaND")));
                dg.setMaPhong(cursor.getInt(cursor.getColumnIndexOrThrow("MaPhong")));
                dg.setSoSao(cursor.getInt(cursor.getColumnIndexOrThrow("SoSao")));
                dg.setNoiDung(cursor.getString(cursor.getColumnIndexOrThrow("NoiDung")));
                dg.setNgayDG(cursor.getString(cursor.getColumnIndexOrThrow("NgayDG")));

                int idxHoTen = cursor.getColumnIndex("HoTen");
                if (idxHoTen != -1 && !cursor.isNull(idxHoTen)) {
                    dg.setHoTenNguoiDung(cursor.getString(idxHoTen));
                }
                int idxSoPhong = cursor.getColumnIndex("SoPhong");
                if (idxSoPhong != -1 && !cursor.isNull(idxSoPhong)) {
                    dg.setSoPhong(cursor.getString(idxSoPhong));
                }
                danhSach.add(dg);
            }
        }
        return danhSach;
    }

    public boolean kiemTraDonDaDanhGia(int maDon) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT MaDG FROM " + DatabaseHelper.TABLE_DANH_GIA + " WHERE MaDon = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDon)})) {
            return cursor.moveToFirst();
        }
    }

    public float tinhTrungBinhSaoTheoPhong(int maPhong) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT AVG(SoSao) FROM " + DatabaseHelper.TABLE_DANH_GIA + " WHERE MaPhong = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maPhong)})) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getFloat(0);
            }
        }
        return 0f;
    }
}

