package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.NguoiDung;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;

public class NguoiDungDao {
    private final DatabaseHelper dbHelper;

    public NguoiDungDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public NguoiDung kiemTraDangNhap(String tenDangNhap, String matKhau) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String matKhauBam = TienIch.bamMatKhauSHA256(matKhau);
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_NGUOI_DUNG +
                " WHERE TenDangNhap = ? AND MatKhau = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{tenDangNhap.trim(), matKhauBam})) {
            if (cursor.moveToFirst()) {
                return docNguoiDungTuCursor(cursor);
            }
        }
        return null;
    }

    public boolean kiemTraTenDangNhapTonTai(String tenDangNhap) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT MaND FROM " + DatabaseHelper.TABLE_NGUOI_DUNG + " WHERE TenDangNhap = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{tenDangNhap.trim()})) {
            return cursor.moveToFirst();
        }
    }

    public long themNguoiDung(NguoiDung nguoiDung) {
        if (kiemTraTenDangNhapTonTai(nguoiDung.getTenDangNhap())) {
            return -1;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TenDangNhap", nguoiDung.getTenDangNhap().trim());
        // Nếu mật khẩu chưa băm 64 ký tự hex thì băm SHA-256
        String matKhau = nguoiDung.getMatKhau();
        if (matKhau != null && matKhau.length() != 64) {
            matKhau = TienIch.bamMatKhauSHA256(matKhau);
        }
        values.put("MatKhau", matKhau);
        values.put("HoTen", nguoiDung.getHoTen());
        values.put("SoDienThoai", nguoiDung.getSoDienThoai());
        values.put("Email", nguoiDung.getEmail());
        values.put("VaiTro", nguoiDung.getVaiTro() != null ? nguoiDung.getVaiTro() : "KhachHang");
        return db.insert(DatabaseHelper.TABLE_NGUOI_DUNG, null, values);
    }

    public NguoiDung layNguoiDungTheoMa(int maND) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_NGUOI_DUNG + " WHERE MaND = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maND)})) {
            if (cursor.moveToFirst()) {
                return docNguoiDungTuCursor(cursor);
            }
        }
        return null;
    }

    public boolean capNhatThongTinCaNhan(int maND, String hoTen, String soDienThoai, String email) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("HoTen", hoTen);
        values.put("SoDienThoai", soDienThoai);
        values.put("Email", email);
        int rows = db.update(DatabaseHelper.TABLE_NGUOI_DUNG, values,
                "MaND = ?", new String[]{String.valueOf(maND)});
        return rows > 0;
    }

    public boolean doiMatKhau(int maND, String matKhauCu, String matKhauMoi) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String matKhauCuBam = TienIch.bamMatKhauSHA256(matKhauCu);
        String sqlKiemTra = "SELECT MaND FROM " + DatabaseHelper.TABLE_NGUOI_DUNG +
                " WHERE MaND = ? AND MatKhau = ?";
        try (Cursor cursor = db.rawQuery(sqlKiemTra, new String[]{String.valueOf(maND), matKhauCuBam})) {
            if (!cursor.moveToFirst()) {
                return false;
            }
        }
        ContentValues values = new ContentValues();
        values.put("MatKhau", TienIch.bamMatKhauSHA256(matKhauMoi));
        int rows = db.update(DatabaseHelper.TABLE_NGUOI_DUNG, values,
                "MaND = ?", new String[]{String.valueOf(maND)});
        return rows > 0;
    }

    public List<NguoiDung> layDanhSachKhachHang() {
        return layDanhSachTheoVaiTro("KhachHang");
    }

    public List<NguoiDung> layDanhSachNhanVien() {
        return layDanhSachTheoVaiTro("NhanVien");
    }

    private List<NguoiDung> layDanhSachTheoVaiTro(String vaiTro) {
        List<NguoiDung> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_NGUOI_DUNG +
                " WHERE VaiTro = ? ORDER BY MaND DESC";
        try (Cursor cursor = db.rawQuery(sql, new String[]{vaiTro})) {
            while (cursor.moveToNext()) {
                danhSach.add(docNguoiDungTuCursor(cursor));
            }
        }
        return danhSach;
    }

    public boolean xoaNguoiDung(int maND) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(DatabaseHelper.TABLE_NGUOI_DUNG,
                    "MaND = ?", new String[]{String.valueOf(maND)});
            return rows > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private NguoiDung docNguoiDungTuCursor(Cursor cursor) {
        NguoiDung nd = new NguoiDung();
        nd.setMaND(cursor.getInt(cursor.getColumnIndexOrThrow("MaND")));
        nd.setTenDangNhap(cursor.getString(cursor.getColumnIndexOrThrow("TenDangNhap")));
        nd.setMatKhau(cursor.getString(cursor.getColumnIndexOrThrow("MatKhau")));
        nd.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow("HoTen")));
        nd.setSoDienThoai(cursor.getString(cursor.getColumnIndexOrThrow("SoDienThoai")));
        nd.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("Email")));
        nd.setVaiTro(cursor.getString(cursor.getColumnIndexOrThrow("VaiTro")));
        return nd;
    }
}

