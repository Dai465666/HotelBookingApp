package com.hotelbooking.app.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ThongKeDao {
    private final DatabaseHelper dbHelper;

    public static class TopPhongThongKe {
        private final String soPhong;
        private final String tenDM;
        private final int soLuotDat;
        private final double tongDoanhThu;

        public TopPhongThongKe(String soPhong, String tenDM, int soLuotDat, double tongDoanhThu) {
            this.soPhong = soPhong;
            this.tenDM = tenDM;
            this.soLuotDat = soLuotDat;
            this.tongDoanhThu = tongDoanhThu;
        }

        public String getSoPhong() {
            return soPhong;
        }

        public String getTenDM() {
            return tenDM;
        }

        public int getSoLuotDat() {
            return soLuotDat;
        }

        public double getTongDoanhThu() {
            return tongDoanhThu;
        }
    }

    public ThongKeDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Tính tổng doanh thu theo Tháng/Năm (thang = 0 là cả năm, nam = 0 là toàn thời gian).
     * Tính trên các đơn đã thanh toán hoặc đã trả phòng.
     */
    public double tinhTongDoanhThuTheoThangNam(int thang, int nam) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKienThoiGian = taoDieuKienThangNam("d.NgayNhan", thang, nam);
        String sql = "SELECT SUM(d.TongTien) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "LEFT JOIN " + DatabaseHelper.TABLE_THANH_TOAN + " tt ON d.MaDon = tt.MaDon " +
                "WHERE (d.TrangThai = 'Đã trả phòng' OR tt.TrangThai = 'Đã thanh toán') " +
                dieuKienThoiGian;
        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getDouble(0);
            }
        }
        return 0;
    }

    public int demSoDonTheoTrangThai(String trangThai) {
        return demSoDonTheoTrangThai(trangThai, 0, 0);
    }

    public int demSoDonTheoTrangThai(String trangThai, int thang, int nam) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKienThoiGian = taoDieuKienThangNam("NgayNhan", thang, nam);
        String sql = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG +
                " WHERE TrangThai = ? " + dieuKienThoiGian;
        try (Cursor cursor = db.rawQuery(sql, new String[]{trangThai})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int demTongDonThanhCong(int thang, int nam) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKienThoiGian = taoDieuKienThangNam("NgayNhan", thang, nam);
        String sql = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG +
                " WHERE TrangThai IN ('Đã xác nhận', 'Đã nhận phòng', 'Đã trả phòng') " + dieuKienThoiGian;
        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public List<TopPhongThongKe> layTopLoaiPhongDatNhieuNhat() {
        return layTopLoaiPhongDatNhieuNhat(0, 0);
    }

    public List<TopPhongThongKe> layTopLoaiPhongDatNhieuNhat(int thang, int nam) {
        List<TopPhongThongKe> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKienThoiGian = taoDieuKienThangNam("d.NgayNhan", thang, nam);

        String sql = "SELECT p.SoPhong, dm.TenDM, COUNT(d.MaDon) AS SoLuotDat, SUM(d.TongTien) AS DoanhThu " +
                "FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "INNER JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "WHERE d.TrangThai != 'Đã hủy' " + dieuKienThoiGian +
                "GROUP BY p.MaPhong, dm.TenDM " +
                "ORDER BY SoLuotDat DESC, DoanhThu DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                String soPhong = cursor.getString(0);
                String tenDM = cursor.getString(1);
                int soLuotDat = cursor.getInt(2);
                double doanhThu = cursor.isNull(3) ? 0 : cursor.getDouble(3);
                danhSach.add(new TopPhongThongKe(soPhong, tenDM, soLuotDat, doanhThu));
            }
        }
        return danhSach;
    }

    private String taoDieuKienThangNam(String tenCotNgay, int thang, int nam) {
        if (nam <= 0) {
            return "";
        }
        if (thang > 0 && thang <= 12) {
            String chuoiThangNam = String.format(Locale.getDefault(), "%04d-%02d%%", nam, thang);
            return " AND " + tenCotNgay + " LIKE '" + chuoiThangNam + "' ";
        } else {
            String chuoiNam = String.format(Locale.getDefault(), "%04d-%%", nam);
            return " AND " + tenCotNgay + " LIKE '" + chuoiNam + "' ";
        }
    }
}

