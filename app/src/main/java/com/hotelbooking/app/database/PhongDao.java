package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.Phong;

import java.util.ArrayList;
import java.util.List;

public class PhongDao {
    private final DatabaseHelper dbHelper;

    public PhongDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Phong> layTatCaPhong() {
        List<Phong> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.*, dm.TenDM FROM " + DatabaseHelper.TABLE_PHONG + " p " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "ORDER BY p.Tang ASC, p.SoPhong ASC";
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                danhSach.add(docPhongTuCursor(cursor));
            }
        }
        return danhSach;
    }

    public Phong layPhongTheoMa(int maPhong) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.*, dm.TenDM FROM " + DatabaseHelper.TABLE_PHONG + " p " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "WHERE p.MaPhong = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maPhong)})) {
            if (cursor.moveToFirst()) {
                return docPhongTuCursor(cursor);
            }
        }
        return null;
    }

    public long themPhong(Phong phong) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("SoPhong", phong.getSoPhong().trim());
        values.put("MaDM", phong.getMaDM());
        values.put("Tang", phong.getTang());
        values.put("GiaMoiDem", phong.getGiaMoiDem());
        values.put("SucChua", phong.getSucChua());
        values.put("TrangThai", phong.getTrangThai());
        values.put("MoTa", phong.getMoTa());
        try {
            return db.insertOrThrow(DatabaseHelper.TABLE_PHONG, null, values);
        } catch (Exception e) {
            return -1;
        }
    }

    public boolean suaPhong(Phong phong) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("SoPhong", phong.getSoPhong().trim());
        values.put("MaDM", phong.getMaDM());
        values.put("Tang", phong.getTang());
        values.put("GiaMoiDem", phong.getGiaMoiDem());
        values.put("SucChua", phong.getSucChua());
        values.put("TrangThai", phong.getTrangThai());
        values.put("MoTa", phong.getMoTa());
        try {
            int rows = db.update(DatabaseHelper.TABLE_PHONG, values,
                    "MaPhong = ?", new String[]{String.valueOf(phong.getMaPhong())});
            return rows > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean xoaPhong(int maPhong) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(DatabaseHelper.TABLE_PHONG,
                    "MaPhong = ?", new String[]{String.valueOf(maPhong)});
            return rows > 0;
        } catch (Exception e) {
            // Phòng đã có đơn đặt phòng tham chiếu FK (ON DELETE RESTRICT)
            return false;
        }
    }

    public boolean capNhatTrangThaiPhong(int maPhong, String trangThaiMoi) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TrangThai", trangThaiMoi);
        int rows = db.update(DatabaseHelper.TABLE_PHONG, values,
                "MaPhong = ?", new String[]{String.valueOf(maPhong)});
        return rows > 0;
    }

    /**
     * Kiểm tra không trùng lịch đặt với công thức:
     * (ngayNhanMoi < ngayTraCu) AND (ngayTraMoi > ngayNhanCu)
     * đối với các đơn có trạng thái khác 'Đã hủy' và 'Đã trả phòng'.
     */
    public boolean kiemTraPhongTrong(int maPhong, String ngayNhan, String ngayTra) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Kiểm tra phòng không ở trạng thái 'Bảo trì'
        String sqlPhong = "SELECT TrangThai FROM " + DatabaseHelper.TABLE_PHONG + " WHERE MaPhong = ?";
        try (Cursor cPhong = db.rawQuery(sqlPhong, new String[]{String.valueOf(maPhong)})) {
            if (cPhong.moveToFirst()) {
                String trangThaiPhong = cPhong.getString(0);
                if ("Bảo trì".equals(trangThaiPhong)) {
                    return false;
                }
            } else {
                return false;
            }
        }

        // Nếu nhận và trả cùng ngày, quy đổi ngayTra so sánh cộng 1 ngày hoặc dùng <= / >= hợp lý
        // Công thức chuẩn Chương 1: (? < NgayTra) AND (? > NgayNhan) với TrangThai != 'Đã hủy'
        String sqlTrungLich = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG +
                " WHERE MaPhong = ? " +
                " AND TrangThai != 'Đã hủy' " +
                " AND TrangThai != 'Đã trả phòng' " +
                " AND (? < NgayTra AND ? > NgayNhan)";
        try (Cursor cursor = db.rawQuery(sqlTrungLich, new String[]{
                String.valueOf(maPhong),
                ngayNhan,
                ngayTra.equals(ngayNhan) ? ngayTra + " 23:59:59" : ngayTra
        })) {
            if (cursor.moveToFirst()) {
                int soDonTrung = cursor.getInt(0);
                return soDonTrung == 0;
            }
        }
        return true;
    }

    /**
     * Tìm kiếm phòng trống theo khoảng ngày, danh mục (maDM = 0 là Tất cả),
     * sức chứa >= soKhach, giá trong khoảng [giaTu, giaDen].
     */
    public List<Phong> timKiemPhong(String ngayNhan, String ngayTra, int maDM, int soKhach, int giaTu, int giaDen) {
        List<Phong> ketQua = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder sql = new StringBuilder();
        List<String> args = new ArrayList<>();

        sql.append("SELECT p.*, dm.TenDM FROM ").append(DatabaseHelper.TABLE_PHONG).append(" p ");
        sql.append("LEFT JOIN ").append(DatabaseHelper.TABLE_DANH_MUC).append(" dm ON p.MaDM = dm.MaDM ");
        sql.append("WHERE p.TrangThai != 'Bảo trì' ");

        if (maDM > 0) {
            sql.append("AND p.MaDM = ? ");
            args.add(String.valueOf(maDM));
        }
        if (soKhach > 0) {
            sql.append("AND p.SucChua >= ? ");
            args.add(String.valueOf(soKhach));
        }
        if (giaTu > 0) {
            sql.append("AND p.GiaMoiDem >= ? ");
            args.add(String.valueOf(giaTu));
        }
        if (giaDen > 0) {
            sql.append("AND p.GiaMoiDem <= ? ");
            args.add(String.valueOf(giaDen));
        }

        sql.append("ORDER BY p.GiaMoiDem ASC, p.SoPhong ASC");

        try (Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (cursor.moveToNext()) {
                Phong phong = docPhongTuCursor(cursor);
                if (ngayNhan != null && !ngayNhan.isEmpty() && ngayTra != null && !ngayTra.isEmpty()) {
                    if (kiemTraPhongTrong(phong.getMaPhong(), ngayNhan, ngayTra)) {
                        ketQua.add(phong);
                    }
                } else {
                    ketQua.add(phong);
                }
            }
        }
        return ketQua;
    }

    private Phong docPhongTuCursor(Cursor cursor) {
        Phong p = new Phong();
        p.setMaPhong(cursor.getInt(cursor.getColumnIndexOrThrow("MaPhong")));
        p.setSoPhong(cursor.getString(cursor.getColumnIndexOrThrow("SoPhong")));
        p.setMaDM(cursor.getInt(cursor.getColumnIndexOrThrow("MaDM")));
        p.setTang(cursor.getInt(cursor.getColumnIndexOrThrow("Tang")));
        p.setGiaMoiDem(cursor.getDouble(cursor.getColumnIndexOrThrow("GiaMoiDem")));
        p.setSucChua(cursor.getInt(cursor.getColumnIndexOrThrow("SucChua")));
        p.setTrangThai(cursor.getString(cursor.getColumnIndexOrThrow("TrangThai")));
        p.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow("MoTa")));
        int idxTenDM = cursor.getColumnIndex("TenDM");
        if (idxTenDM != -1 && !cursor.isNull(idxTenDM)) {
            p.setTenDM(cursor.getString(idxTenDM));
        }
        return p;
    }
}

