package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.ThanhToan;
import com.hotelbooking.app.utils.TienIch;

public class ThanhToanDao {
    private final DatabaseHelper dbHelper;

    public ThanhToanDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long ghiNhanThanhToan(ThanhToan thanhToan) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("MaDon", thanhToan.getMaDon());
        values.put("SoTien", thanhToan.getSoTien());
        values.put("PhuongThuc", thanhToan.getPhuongThuc());
        values.put("NgayThanhToan", thanhToan.getNgayThanhToan() != null
                ? thanhToan.getNgayThanhToan() : TienIch.layNgayHienTai());
        values.put("TrangThai", thanhToan.getTrangThai() != null
                ? thanhToan.getTrangThai() : "Đã thanh toán");

        // Kiểm tra xem đơn này đã có bản ghi ThanhToan chưa
        ThanhToan hienTai = layThongTinThanhToan(thanhToan.getMaDon());
        long ketQua;
        if (hienTai != null) {
            int rows = db.update(DatabaseHelper.TABLE_THANH_TOAN, values,
                    "MaDon = ?", new String[]{String.valueOf(thanhToan.getMaDon())});
            ketQua = rows > 0 ? hienTai.getMaTT() : -1;
        } else {
            ketQua = db.insert(DatabaseHelper.TABLE_THANH_TOAN, null, values);
        }

        // Nếu đơn đang ở trạng thái 'Chờ xác nhận', tự động chuyển sang 'Đã xác nhận' khi đã thanh toán
        if (ketQua > 0) {
            String sqlTrangThaiDon = "SELECT TrangThai FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " WHERE MaDon = ?";
            try (Cursor cursor = db.rawQuery(sqlTrangThaiDon, new String[]{String.valueOf(thanhToan.getMaDon())})) {
                if (cursor.moveToFirst()) {
                    String trangThaiDon = cursor.getString(0);
                    if ("Chờ xác nhận".equals(trangThaiDon)) {
                        ContentValues updateDon = new ContentValues();
                        updateDon.put("TrangThai", "Đã xác nhận");
                        db.update(DatabaseHelper.TABLE_DON_DAT_PHONG, updateDon,
                                "MaDon = ?", new String[]{String.valueOf(thanhToan.getMaDon())});
                    }
                }
            }
        }
        return ketQua;
    }

    public ThanhToan layThongTinThanhToan(int maDon) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_THANH_TOAN +
                " WHERE MaDon = ? ORDER BY MaTT DESC LIMIT 1";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDon)})) {
            if (cursor.moveToFirst()) {
                ThanhToan tt = new ThanhToan();
                tt.setMaTT(cursor.getInt(cursor.getColumnIndexOrThrow("MaTT")));
                tt.setMaDon(cursor.getInt(cursor.getColumnIndexOrThrow("MaDon")));
                tt.setSoTien(cursor.getDouble(cursor.getColumnIndexOrThrow("SoTien")));
                tt.setPhuongThuc(cursor.getString(cursor.getColumnIndexOrThrow("PhuongThuc")));
                tt.setNgayThanhToan(cursor.getString(cursor.getColumnIndexOrThrow("NgayThanhToan")));
                tt.setTrangThai(cursor.getString(cursor.getColumnIndexOrThrow("TrangThai")));
                return tt;
            }
        }
        return null;
    }
}

