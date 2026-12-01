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
     * Tính tổng doanh thu linh hoạt theo khoảng ngày (Từ ngày - Đến ngày), loại phòng (maDM), và tháng/năm.
     */
    public double tinhTongDoanhThuNangCao(String tuNgay, String denNgay, int maDM, int thang, int nam) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKien = taoDieuKienLoc("d", "p", tuNgay, denNgay, maDM, thang, nam);

        String sql = "SELECT SUM(d.TongTien) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "INNER JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "LEFT JOIN " + DatabaseHelper.TABLE_THANH_TOAN + " tt ON d.MaDon = tt.MaDon " +
                "WHERE (d.TrangThai = 'Đã trả phòng' OR tt.TrangThai = 'Đã thanh toán') " +
                dieuKien;

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getDouble(0);
            }
        }
        return 0;
    }

    public double tinhTongDoanhThuTheoThangNam(int thang, int nam) {
        return tinhTongDoanhThuNangCao(null, null, 0, thang, nam);
    }

    public int demSoDonTheoTrangThaiNangCao(String trangThai, String tuNgay, String denNgay, int maDM, int thang, int nam) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKien = taoDieuKienLoc("d", "p", tuNgay, denNgay, maDM, thang, nam);

        String sql = "SELECT COUNT(d.MaDon) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "INNER JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "WHERE d.TrangThai = ? " + dieuKien;

        try (Cursor cursor = db.rawQuery(sql, new String[]{trangThai})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int demSoDonTheoTrangThai(String trangThai) {
        return demSoDonTheoTrangThaiNangCao(trangThai, null, null, 0, 0, 0);
    }

    public int demSoDonTheoTrangThai(String trangThai, int thang, int nam) {
        return demSoDonTheoTrangThaiNangCao(trangThai, null, null, 0, thang, nam);
    }

    public int demTongDonThanhCongNangCao(String tuNgay, String denNgay, int maDM, int thang, int nam) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKien = taoDieuKienLoc("d", "p", tuNgay, denNgay, maDM, thang, nam);

        String sql = "SELECT COUNT(d.MaDon) FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "INNER JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "WHERE d.TrangThai IN ('Đã xác nhận', 'Đã nhận phòng', 'Đã trả phòng') " + dieuKien;

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int demTongDonThanhCong(int thang, int nam) {
        return demTongDonThanhCongNangCao(null, null, 0, thang, nam);
    }

    public List<TopPhongThongKe> layTopLoaiPhongDatNhieuNhatNangCao(String tuNgay, String denNgay, int maDM, int thang, int nam) {
        List<TopPhongThongKe> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String dieuKien = taoDieuKienLoc("d", "p", tuNgay, denNgay, maDM, thang, nam);

        String sql = "SELECT p.SoPhong, dm.TenDM, COUNT(d.MaDon) AS SoLuotDat, SUM(d.TongTien) AS DoanhThu " +
                "FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "INNER JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "WHERE d.TrangThai != 'Đã hủy' " + dieuKien +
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

    public List<TopPhongThongKe> layTopLoaiPhongDatNhieuNhat() {
        return layTopLoaiPhongDatNhieuNhatNangCao(null, null, 0, 0, 0);
    }

    public List<TopPhongThongKe> layTopLoaiPhongDatNhieuNhat(int thang, int nam) {
        return layTopLoaiPhongDatNhieuNhatNangCao(null, null, 0, thang, nam);
    }

    /**
     * Tạo điều kiện lọc SQL linh hoạt:
     * 1. Nếu có nhập Từ ngày / Đến ngày: Lọc theo khoảng ngày (BETWEEN / >= / <=).
     * 2. Nếu không nhập khoảng ngày: Lọc theo Tháng/Năm.
     * 3. Nếu có chọn Loại phòng (maDM > 0): Lọc thêm theo MaDM.
     */
    private String taoDieuKienLoc(String tenBangDon, String tenBangPhong, String tuNgay, String denNgay, int maDM, int thang, int nam) {
        StringBuilder sb = new StringBuilder();

        boolean coTuNgay = (tuNgay != null && !tuNgay.trim().isEmpty());
        boolean coDenNgay = (denNgay != null && !denNgay.trim().isEmpty());

        if (coTuNgay && coDenNgay) {
            sb.append(" AND ").append(tenBangDon).append(".NgayNhan >= '").append(tuNgay.trim()).append("' ");
            sb.append(" AND ").append(tenBangDon).append(".NgayNhan <= '").append(denNgay.trim()).append("' ");
        } else if (coTuNgay) {
            sb.append(" AND ").append(tenBangDon).append(".NgayNhan >= '").append(tuNgay.trim()).append("' ");
        } else if (coDenNgay) {
            sb.append(" AND ").append(tenBangDon).append(".NgayNhan <= '").append(denNgay.trim()).append("' ");
        } else {
            if (nam > 0) {
                if (thang > 0 && thang <= 12) {
                    String chuoiThangNam = String.format(Locale.getDefault(), "%04d-%02d%%", nam, thang);
                    sb.append(" AND ").append(tenBangDon).append(".NgayNhan LIKE '").append(chuoiThangNam).append("' ");
                } else {
                    String chuoiNam = String.format(Locale.getDefault(), "%04d-%%", nam);
                    sb.append(" AND ").append(tenBangDon).append(".NgayNhan LIKE '").append(chuoiNam).append("' ");
                }
            }
        }

        if (maDM > 0 && tenBangPhong != null) {
            sb.append(" AND ").append(tenBangPhong).append(".MaDM = ").append(maDM).append(" ");
        }

        return sb.toString();
    }
}
