package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.DichVu;
import com.hotelbooking.app.models.SuDungDichVu;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;

public class SuDungDichVuDao {
    private final DatabaseHelper dbHelper;
    private final DichVuDao dichVuDao;

    public SuDungDichVuDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
        this.dichVuDao = new DichVuDao(context);
    }

    public long themDichVuVaoDon(SuDungDichVu suDungDichVu) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("MaDon", suDungDichVu.getMaDon());
        values.put("MaDV", suDungDichVu.getMaDV());
        values.put("SoLuong", suDungDichVu.getSoLuong());
        values.put("ThanhTien", suDungDichVu.getThanhTien());
        values.put("NgaySuDung", suDungDichVu.getNgaySuDung() != null
                ? suDungDichVu.getNgaySuDung() : TienIch.layNgayHienTai());
        return db.insert(DatabaseHelper.TABLE_SU_DUNG_DICH_VU, null, values);
    }

    public long themDichVuVaoDon(int maDon, int maDV, int soLuong) {
        DichVu dichVu = dichVuDao.layDichVuTheoMa(maDV);
        if (dichVu == null || soLuong <= 0) {
            return -1;
        }
        double thanhTien = dichVu.getDonGia() * soLuong;
        SuDungDichVu sddv = new SuDungDichVu(maDon, maDV, soLuong, thanhTien, TienIch.layNgayHienTai());
        return themDichVuVaoDon(sddv);
    }

    public List<SuDungDichVu> layDanhSachDichVuTheoDon(int maDon) {
        List<SuDungDichVu> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT sd.*, dv.TenDV, dv.DonGia, dv.DonViTinh " +
                "FROM " + DatabaseHelper.TABLE_SU_DUNG_DICH_VU + " sd " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DICH_VU + " dv ON sd.MaDV = dv.MaDV " +
                "WHERE sd.MaDon = ? ORDER BY sd.MaSD DESC";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDon)})) {
            while (cursor.moveToNext()) {
                SuDungDichVu sd = new SuDungDichVu();
                sd.setMaSD(cursor.getInt(cursor.getColumnIndexOrThrow("MaSD")));
                sd.setMaDon(cursor.getInt(cursor.getColumnIndexOrThrow("MaDon")));
                sd.setMaDV(cursor.getInt(cursor.getColumnIndexOrThrow("MaDV")));
                sd.setSoLuong(cursor.getInt(cursor.getColumnIndexOrThrow("SoLuong")));
                sd.setThanhTien(cursor.getDouble(cursor.getColumnIndexOrThrow("ThanhTien")));
                sd.setNgaySuDung(cursor.getString(cursor.getColumnIndexOrThrow("NgaySuDung")));

                int idxTenDV = cursor.getColumnIndex("TenDV");
                if (idxTenDV != -1 && !cursor.isNull(idxTenDV)) {
                    sd.setTenDV(cursor.getString(idxTenDV));
                }
                int idxDonGia = cursor.getColumnIndex("DonGia");
                if (idxDonGia != -1 && !cursor.isNull(idxDonGia)) {
                    sd.setDonGia(cursor.getDouble(idxDonGia));
                }
                int idxDVT = cursor.getColumnIndex("DonViTinh");
                if (idxDVT != -1 && !cursor.isNull(idxDVT)) {
                    sd.setDonViTinh(cursor.getString(idxDVT));
                }
                danhSach.add(sd);
            }
        }
        return danhSach;
    }

    public double tinhTongTienDichVuTheoDon(int maDon) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(ThanhTien) FROM " + DatabaseHelper.TABLE_SU_DUNG_DICH_VU +
                " WHERE MaDon = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDon)})) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getDouble(0);
            }
        }
        return 0;
    }

    public boolean xoaSuDungDichVu(int maSD) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_SU_DUNG_DICH_VU,
                "MaSD = ?", new String[]{String.valueOf(maSD)});
        return rows > 0;
    }
}

