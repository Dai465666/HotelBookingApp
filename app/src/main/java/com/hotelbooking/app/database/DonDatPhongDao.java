package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.models.Phong;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;

public class DonDatPhongDao {
    private final DatabaseHelper dbHelper;
    private final PhongDao phongDao;
    private final SuDungDichVuDao suDungDichVuDao;

    public DonDatPhongDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
        this.phongDao = new PhongDao(context);
        this.suDungDichVuDao = new SuDungDichVuDao(context);
    }

    /**
     * Công thức tính tổng tiền:
     * TongTien = (soDem * GiaMoiDem) + tongTienDichVu
     * (nếu nhận/trả cùng ngày thì tính tối thiểu 1 đêm)
     */
    public double tinhTongTien(int maPhong, String ngayNhan, String ngayTra, int maDon) {
        int soDem = TienIch.tinhSoDem(ngayNhan, ngayTra);
        Phong phong = phongDao.layPhongTheoMa(maPhong);
        double giaMoiDem = (phong != null) ? phong.getGiaMoiDem() : 0;
        double tongTienDichVu = (maDon > 0) ? suDungDichVuDao.tinhTongTienDichVuTheoDon(maDon) : 0;
        return (soDem * giaMoiDem) + tongTienDichVu;
    }

    public long taoDonDatPhong(DonDatPhong donDatPhong) {
        if (!phongDao.kiemTraPhongTrong(donDatPhong.getMaPhong(),
                donDatPhong.getNgayNhan(), donDatPhong.getNgayTra())) {
            return -1;
        }
        double tongTienBanDau = tinhTongTien(
                donDatPhong.getMaPhong(),
                donDatPhong.getNgayNhan(),
                donDatPhong.getNgayTra(),
                0
        );
        donDatPhong.setTongTien(tongTienBanDau);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("MaND", donDatPhong.getMaND());
        values.put("MaPhong", donDatPhong.getMaPhong());
        values.put("NgayNhan", donDatPhong.getNgayNhan());
        values.put("NgayTra", donDatPhong.getNgayTra());
        values.put("SoKhach", donDatPhong.getSoKhach());
        values.put("TongTien", donDatPhong.getTongTien());
        values.put("TrangThai", donDatPhong.getTrangThai() != null ? donDatPhong.getTrangThai() : "Chờ xác nhận");
        values.put("NgayTao", donDatPhong.getNgayTao() != null ? donDatPhong.getNgayTao() : TienIch.layNgayHienTai());

        long maDon = db.insert(DatabaseHelper.TABLE_DON_DAT_PHONG, null, values);
        if (maDon > 0) {
            phongDao.capNhatTrangThaiPhong(donDatPhong.getMaPhong(), "Đã đặt");
        }
        return maDon;
    }

    public DonDatPhong layDonTheoMa(int maDon) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT d.*, nd.HoTen AS TenKhachHang, nd.SoDienThoai AS SoDienThoaiKhach, " +
                "p.SoPhong, p.GiaMoiDem, dm.TenDM, " +
                "(SELECT tt.TrangThai FROM " + DatabaseHelper.TABLE_THANH_TOAN + " tt WHERE tt.MaDon = d.MaDon ORDER BY tt.MaTT DESC LIMIT 1) AS TrangThaiTT " +
                "FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "LEFT JOIN " + DatabaseHelper.TABLE_NGUOI_DUNG + " nd ON d.MaND = nd.MaND " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "WHERE d.MaDon = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maDon)})) {
            if (cursor.moveToFirst()) {
                return docDonTuCursor(cursor);
            }
        }
        return null;
    }

    public List<DonDatPhong> layDanhSachDonTheoNguoiDung(int maND) {
        List<DonDatPhong> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT d.*, nd.HoTen AS TenKhachHang, nd.SoDienThoai AS SoDienThoaiKhach, " +
                "p.SoPhong, p.GiaMoiDem, dm.TenDM, " +
                "(SELECT tt.TrangThai FROM " + DatabaseHelper.TABLE_THANH_TOAN + " tt WHERE tt.MaDon = d.MaDon ORDER BY tt.MaTT DESC LIMIT 1) AS TrangThaiTT " +
                "FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "LEFT JOIN " + DatabaseHelper.TABLE_NGUOI_DUNG + " nd ON d.MaND = nd.MaND " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "WHERE d.MaND = ? ORDER BY d.MaDon DESC";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(maND)})) {
            while (cursor.moveToNext()) {
                danhSach.add(docDonTuCursor(cursor));
            }
        }
        return danhSach;
    }

    public List<DonDatPhong> layTatCaDonDatPhong() {
        List<DonDatPhong> danhSach = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT d.*, nd.HoTen AS TenKhachHang, nd.SoDienThoai AS SoDienThoaiKhach, " +
                "p.SoPhong, p.GiaMoiDem, dm.TenDM, " +
                "(SELECT tt.TrangThai FROM " + DatabaseHelper.TABLE_THANH_TOAN + " tt WHERE tt.MaDon = d.MaDon ORDER BY tt.MaTT DESC LIMIT 1) AS TrangThaiTT " +
                "FROM " + DatabaseHelper.TABLE_DON_DAT_PHONG + " d " +
                "LEFT JOIN " + DatabaseHelper.TABLE_NGUOI_DUNG + " nd ON d.MaND = nd.MaND " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PHONG + " p ON d.MaPhong = p.MaPhong " +
                "LEFT JOIN " + DatabaseHelper.TABLE_DANH_MUC + " dm ON p.MaDM = dm.MaDM " +
                "ORDER BY d.MaDon DESC";
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                danhSach.add(docDonTuCursor(cursor));
            }
        }
        return danhSach;
    }

    public boolean capNhatTrangThaiDon(int maDon, String trangThaiMoi) {
        DonDatPhong don = layDonTheoMa(maDon);
        if (don == null) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TrangThai", trangThaiMoi);
        int rows = db.update(DatabaseHelper.TABLE_DON_DAT_PHONG, values,
                "MaDon = ?", new String[]{String.valueOf(maDon)});
        if (rows > 0) {
            // Tự động đồng bộ trạng thái phòng theo đúng nghiệp vụ:
            // - Duyệt đơn ('Đã xác nhận') -> Phòng 'Đã đặt'
            // - Check-in ('Đã nhận phòng') -> Phòng 'Đang ở'
            // - Check-out ('Đã trả phòng') hoặc 'Đã hủy' -> Phòng 'Trống'
            if ("Đã xác nhận".equals(trangThaiMoi)) {
                phongDao.capNhatTrangThaiPhong(don.getMaPhong(), "Đã đặt");
            } else if ("Đã nhận phòng".equals(trangThaiMoi)) {
                phongDao.capNhatTrangThaiPhong(don.getMaPhong(), "Đang ở");
            } else if ("Đã trả phòng".equals(trangThaiMoi) || "Đã hủy".equals(trangThaiMoi)) {
                phongDao.capNhatTrangThaiPhong(don.getMaPhong(), "Trống");
            }
            return true;
        }
        return false;
    }

    public boolean huyDonDatPhong(int maDon) {
        return capNhatTrangThaiDon(maDon, "Đã hủy");
    }

    public double capNhatTongTien(int maDon) {
        DonDatPhong don = layDonTheoMa(maDon);
        if (don == null) {
            return 0;
        }
        double tongTienMoi = tinhTongTien(don.getMaPhong(), don.getNgayNhan(), don.getNgayTra(), maDon);
        capNhatTongTien(maDon, tongTienMoi);
        return tongTienMoi;
    }

    public boolean capNhatTongTien(int maDon, double tongTienMoi) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("TongTien", tongTienMoi);
        int rows = db.update(DatabaseHelper.TABLE_DON_DAT_PHONG, values,
                "MaDon = ?", new String[]{String.valueOf(maDon)});
        return rows > 0;
    }

    private DonDatPhong docDonTuCursor(Cursor cursor) {
        DonDatPhong d = new DonDatPhong();
        d.setMaDon(cursor.getInt(cursor.getColumnIndexOrThrow("MaDon")));
        d.setMaND(cursor.getInt(cursor.getColumnIndexOrThrow("MaND")));
        d.setMaPhong(cursor.getInt(cursor.getColumnIndexOrThrow("MaPhong")));
        d.setNgayNhan(cursor.getString(cursor.getColumnIndexOrThrow("NgayNhan")));
        d.setNgayTra(cursor.getString(cursor.getColumnIndexOrThrow("NgayTra")));
        d.setSoKhach(cursor.getInt(cursor.getColumnIndexOrThrow("SoKhach")));
        d.setTongTien(cursor.getDouble(cursor.getColumnIndexOrThrow("TongTien")));
        d.setTrangThai(cursor.getString(cursor.getColumnIndexOrThrow("TrangThai")));
        d.setNgayTao(cursor.getString(cursor.getColumnIndexOrThrow("NgayTao")));

        int idxTenKH = cursor.getColumnIndex("TenKhachHang");
        if (idxTenKH != -1 && !cursor.isNull(idxTenKH)) {
            d.setTenKhachHang(cursor.getString(idxTenKH));
        }
        int idxSDT = cursor.getColumnIndex("SoDienThoaiKhach");
        if (idxSDT != -1 && !cursor.isNull(idxSDT)) {
            d.setSoDienThoaiKhach(cursor.getString(idxSDT));
        }
        int idxSoPhong = cursor.getColumnIndex("SoPhong");
        if (idxSoPhong != -1 && !cursor.isNull(idxSoPhong)) {
            d.setSoPhong(cursor.getString(idxSoPhong));
        }
        int idxGia = cursor.getColumnIndex("GiaMoiDem");
        if (idxGia != -1 && !cursor.isNull(idxGia)) {
            d.setGiaMoiDem(cursor.getDouble(idxGia));
        }
        int idxTenDM = cursor.getColumnIndex("TenDM");
        if (idxTenDM != -1 && !cursor.isNull(idxTenDM)) {
            d.setTenDM(cursor.getString(idxTenDM));
        }
        int idxTT = cursor.getColumnIndex("TrangThaiTT");
        if (idxTT != -1 && !cursor.isNull(idxTT)) {
            d.setTrangThaiThanhToan(cursor.getString(idxTT));
        } else {
            d.setTrangThaiThanhToan("Chưa thanh toán");
        }
        return d;
    }
}

