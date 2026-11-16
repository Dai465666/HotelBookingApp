package com.hotelbooking.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.hotelbooking.app.utils.TienIch;

import java.util.Calendar;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "QuanLyDatPhongKhachSan.db";
    public static final int DATABASE_VERSION = 1;

    // Tên 8 bảng CSDL
    public static final String TABLE_NGUOI_DUNG = "NguoiDung";
    public static final String TABLE_DANH_MUC = "DanhMuc";
    public static final String TABLE_PHONG = "Phong";
    public static final String TABLE_DON_DAT_PHONG = "DonDatPhong";
    public static final String TABLE_THANH_TOAN = "ThanhToan";
    public static final String TABLE_DICH_VU = "DichVu";
    public static final String TABLE_SU_DUNG_DICH_VU = "SuDungDichVu";
    public static final String TABLE_DANH_GIA = "DanhGia";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Bảng NguoiDung
        String taoBangNguoiDung = "CREATE TABLE " + TABLE_NGUOI_DUNG + " (" +
                "MaND INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "TenDangNhap TEXT UNIQUE NOT NULL, " +
                "MatKhau TEXT NOT NULL, " +
                "HoTen TEXT NOT NULL, " +
                "SoDienThoai TEXT, " +
                "Email TEXT, " +
                "VaiTro TEXT NOT NULL CHECK(VaiTro IN ('KhachHang', 'NhanVien', 'QuanTri'))" +
                ");";

        // 2. Bảng DanhMuc
        String taoBangDanhMuc = "CREATE TABLE " + TABLE_DANH_MUC + " (" +
                "MaDM INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "TenDM TEXT NOT NULL, " +
                "MoTa TEXT" +
                ");";

        // 3. Bảng Phong
        String taoBangPhong = "CREATE TABLE " + TABLE_PHONG + " (" +
                "MaPhong INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "SoPhong TEXT UNIQUE NOT NULL, " +
                "MaDM INTEGER NOT NULL, " +
                "Tang INTEGER NOT NULL, " +
                "GiaMoiDem REAL NOT NULL, " +
                "SucChua INTEGER NOT NULL, " +
                "TrangThai TEXT NOT NULL CHECK(TrangThai IN ('Trống', 'Đã đặt', 'Đang ở', 'Bảo trì')), " +
                "MoTa TEXT, " +
                "FOREIGN KEY(MaDM) REFERENCES " + TABLE_DANH_MUC + "(MaDM) ON DELETE RESTRICT" +
                ");";

        // 4. Bảng DonDatPhong
        String taoBangDonDatPhong = "CREATE TABLE " + TABLE_DON_DAT_PHONG + " (" +
                "MaDon INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MaND INTEGER NOT NULL, " +
                "MaPhong INTEGER NOT NULL, " +
                "NgayNhan TEXT NOT NULL, " +
                "NgayTra TEXT NOT NULL, " +
                "SoKhach INTEGER NOT NULL, " +
                "TongTien REAL NOT NULL, " +
                "TrangThai TEXT NOT NULL CHECK(TrangThai IN ('Chờ xác nhận', 'Đã xác nhận', 'Đã nhận phòng', 'Đã trả phòng', 'Đã hủy', 'Đã thanh toán')), " +
                "NgayTao TEXT NOT NULL, " +
                "FOREIGN KEY(MaND) REFERENCES " + TABLE_NGUOI_DUNG + "(MaND) ON DELETE CASCADE, " +
                "FOREIGN KEY(MaPhong) REFERENCES " + TABLE_PHONG + "(MaPhong) ON DELETE RESTRICT" +
                ");";

        // 5. Bảng ThanhToan
        String taoBangThanhToan = "CREATE TABLE " + TABLE_THANH_TOAN + " (" +
                "MaTT INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MaDon INTEGER NOT NULL, " +
                "SoTien REAL NOT NULL, " +
                "PhuongThuc TEXT NOT NULL CHECK(PhuongThuc IN ('Tiền mặt', 'Chuyển khoản', 'Thẻ')), " +
                "NgayThanhToan TEXT, " +
                "TrangThai TEXT NOT NULL CHECK(TrangThai IN ('Chưa thanh toán', 'Đã thanh toán')), " +
                "FOREIGN KEY(MaDon) REFERENCES " + TABLE_DON_DAT_PHONG + "(MaDon) ON DELETE CASCADE" +
                ");";

        // 6. Bảng DichVu
        String taoBangDichVu = "CREATE TABLE " + TABLE_DICH_VU + " (" +
                "MaDV INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "TenDV TEXT NOT NULL, " +
                "DonGia REAL NOT NULL, " +
                "DonViTinh TEXT NOT NULL, " +
                "MoTa TEXT" +
                ");";

        // 7. Bảng SuDungDichVu
        String taoBangSuDungDichVu = "CREATE TABLE " + TABLE_SU_DUNG_DICH_VU + " (" +
                "MaSD INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MaDon INTEGER NOT NULL, " +
                "MaDV INTEGER NOT NULL, " +
                "SoLuong INTEGER NOT NULL, " +
                "ThanhTien REAL NOT NULL, " +
                "NgaySuDung TEXT NOT NULL, " +
                "FOREIGN KEY(MaDon) REFERENCES " + TABLE_DON_DAT_PHONG + "(MaDon) ON DELETE CASCADE, " +
                "FOREIGN KEY(MaDV) REFERENCES " + TABLE_DICH_VU + "(MaDV) ON DELETE RESTRICT" +
                ");";

        // 8. Bảng DanhGia
        String taoBangDanhGia = "CREATE TABLE " + TABLE_DANH_GIA + " (" +
                "MaDG INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MaDon INTEGER UNIQUE NOT NULL, " +
                "MaND INTEGER NOT NULL, " +
                "MaPhong INTEGER NOT NULL, " +
                "SoSao INTEGER NOT NULL CHECK(SoSao >= 1 AND SoSao <= 5), " +
                "NoiDung TEXT, " +
                "NgayDG TEXT NOT NULL, " +
                "FOREIGN KEY(MaDon) REFERENCES " + TABLE_DON_DAT_PHONG + "(MaDon) ON DELETE CASCADE, " +
                "FOREIGN KEY(MaND) REFERENCES " + TABLE_NGUOI_DUNG + "(MaND) ON DELETE CASCADE, " +
                "FOREIGN KEY(MaPhong) REFERENCES " + TABLE_PHONG + "(MaPhong) ON DELETE CASCADE" +
                ");";

        db.execSQL(taoBangNguoiDung);
        db.execSQL(taoBangDanhMuc);
        db.execSQL(taoBangPhong);
        db.execSQL(taoBangDonDatPhong);
        db.execSQL(taoBangThanhToan);
        db.execSQL(taoBangDichVu);
        db.execSQL(taoBangSuDungDichVu);
        db.execSQL(taoBangDanhGia);

        khoiTaoDuLieuMau(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DANH_GIA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SU_DUNG_DICH_VU);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DICH_VU);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_THANH_TOAN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DON_DAT_PHONG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PHONG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DANH_MUC);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NGUOI_DUNG);
        onCreate(db);
    }

    private void khoiTaoDuLieuMau(SQLiteDatabase db) {
        // 1. Seed 3 tài khoản mẫu (mật khẩu băm SHA-256)
        chenNguoiDungMau(db, "admin", TienIch.bamMatKhauSHA256("admin123"),
                "Quản Trị Viên Hệ Thống", "0901234567", "admin@hotelbooking.com", "QuanTri");
        chenNguoiDungMau(db, "staff", TienIch.bamMatKhauSHA256("123456"),
                "Trần Văn Lễ Tân", "0912345678", "staff@hotelbooking.com", "NhanVien");
        chenNguoiDungMau(db, "customer", TienIch.bamMatKhauSHA256("123456"),
                "Nguyễn Văn Khách", "0987654321", "customer@gmail.com", "KhachHang");

        // 2. Seed 4 danh mục mẫu
        long maDMStandard = chenDanhMucMau(db, "Standard",
                "Phòng tiêu chuẩn tiện nghi đầy đủ, phù hợp cho 1-2 khách lưu trú ngắn ngày.");
        long maDMDeluxe = chenDanhMucMau(db, "Deluxe",
                "Phòng cao cấp diện tích rộng, có ban công hướng phố và nội thất sang trọng.");
        long maDMSuite = chenDanhMucMau(db, "Suite",
                "Phòng hạng thương gia có phòng khách riêng biệt, bồn tắm nằm cao cấp.");
        long maDMFamily = chenDanhMucMau(db, "Family Suite",
                "Phòng gia đình 2 giường lớn rộng rãi, không gian sinh hoạt chung ấm cúng.");

        // 3. Seed 8 phòng mẫu phân bổ các tầng (Tầng 1 -> Tầng 4) và loại phòng
        chenPhongMau(db, "101", (int) maDMStandard, 1, 450000, 2, "Trống",
                "Phòng đơn tiêu chuẩn tầng 1, cửa sổ thoáng mát, Wifi tốc độ cao.");
        chenPhongMau(db, "102", (int) maDMStandard, 1, 500000, 2, "Trống",
                "Phòng đôi tiêu chuẩn tầng 1, trang bị TV Smart 43 inch, điều hòa 2 chiều.");
        chenPhongMau(db, "201", (int) maDMDeluxe, 2, 750000, 2, "Trống",
                "Phòng Deluxe tầng 2 có ban công hướng vườn, bàn làm việc rộng rãi.");
        chenPhongMau(db, "202", (int) maDMDeluxe, 2, 800000, 3, "Trống",
                "Phòng Deluxe 1 giường đôi + 1 giường phụ tầng 2, có minibar đầy đủ.");
        chenPhongMau(db, "301", (int) maDMSuite, 3, 1200000, 2, "Trống",
                "Phòng Suite VIP tầng 3, phòng khách riêng, bồn tắm sục thư giãn.");
        chenPhongMau(db, "302", (int) maDMSuite, 3, 1350000, 3, "Trống",
                "Phòng Executive Suite tầng 3, tầm nhìn toàn cảnh thành phố tuyệt đẹp.");
        chenPhongMau(db, "401", (int) maDMFamily, 4, 1500000, 4, "Trống",
                "Phòng Family Suite tầng 4 với 2 giường King size, phù hợp gia đình 4 người.");
        chenPhongMau(db, "402", (int) maDMFamily, 4, 1700000, 5, "Bảo trì",
                "Phòng Grand Family Suite tầng 4 có khu bếp nhỏ và bàn ăn gia đình.");

        // 4. Seed 4 dịch vụ mẫu theo đúng đặc tả
        chenDichVuMau(db, "Ăn sáng buffet", 50000, "Suất",
                "Buffet sáng hơn 30 món Á - Âu tại nhà hàng tầng trệt từ 6:00 - 9:30.");
        chenDichVuMau(db, "Giặt ủi", 30000, "Kg",
                "Dịch vụ giặt sấy và ủi phẳng quần áo lấy nhanh trong ngày.");
        chenDichVuMau(db, "Đưa đón sân bay", 200000, "Lượt",
                "Xe ô tô 4-7 chỗ đưa đón tận nơi từ sân bay về khách sạn hoặc ngược lại.");
        chenDichVuMau(db, "Nước ngọt minibar", 15000, "Lon",
                "Nước giải khát ướp lạnh có sẵn trong tủ lạnh minibar tại phòng.");

        // 5. Seed dữ liệu đơn đặt phòng mẫu trong tháng hiện tại để kiểm thử Thống kê & Lịch sử
        Calendar cal = Calendar.getInstance();
        int namHienTai = cal.get(Calendar.YEAR);
        int thangHienTai = cal.get(Calendar.MONTH) + 1;
        String tienToThang = String.format(Locale.getDefault(), "%04d-%02d", namHienTai, thangHienTai);

        // Đơn 1: Đã trả phòng và đã thanh toán (để Khách hàng có thể thử Đánh giá phòng và Admin xem Thống kê)
        ContentValues don1 = new ContentValues();
        don1.put("MaND", 3); // customer
        don1.put("MaPhong", 1); // Phòng 101 (450.000/đêm)
        don1.put("NgayNhan", tienToThang + "-01");
        don1.put("NgayTra", tienToThang + "-03"); // 2 đêm = 900.000 + 100.000 DV = 1.000.000
        don1.put("SoKhach", 2);
        don1.put("TongTien", 1000000);
        don1.put("TrangThai", "Đã trả phòng");
        don1.put("NgayTao", tienToThang + "-01");
        long maDon1 = db.insert(TABLE_DON_DAT_PHONG, null, don1);

        if (maDon1 > 0) {
            ContentValues sddv1 = new ContentValues();
            sddv1.put("MaDon", maDon1);
            sddv1.put("MaDV", 1); // Ăn sáng buffet
            sddv1.put("SoLuong", 2);
            sddv1.put("ThanhTien", 100000);
            sddv1.put("NgaySuDung", tienToThang + "-02");
            db.insert(TABLE_SU_DUNG_DICH_VU, null, sddv1);

            ContentValues tt1 = new ContentValues();
            tt1.put("MaDon", maDon1);
            tt1.put("SoTien", 1000000);
            tt1.put("PhuongThuc", "Chuyển khoản");
            tt1.put("NgayThanhToan", tienToThang + "-03");
            tt1.put("TrangThai", "Đã thanh toán");
            db.insert(TABLE_THANH_TOAN, null, tt1);
        }
    }

    private long chenNguoiDungMau(SQLiteDatabase db, String tenDangNhap, String matKhauBam,
                                  String hoTen, String soDienThoai, String email, String vaiTro) {
        ContentValues values = new ContentValues();
        values.put("TenDangNhap", tenDangNhap);
        values.put("MatKhau", matKhauBam);
        values.put("HoTen", hoTen);
        values.put("SoDienThoai", soDienThoai);
        values.put("Email", email);
        values.put("VaiTro", vaiTro);
        return db.insert(TABLE_NGUOI_DUNG, null, values);
    }

    private long chenDanhMucMau(SQLiteDatabase db, String tenDM, String moTa) {
        ContentValues values = new ContentValues();
        values.put("TenDM", tenDM);
        values.put("MoTa", moTa);
        return db.insert(TABLE_DANH_MUC, null, values);
    }

    private long chenPhongMau(SQLiteDatabase db, String soPhong, int maDM, int tang,
                              double giaMoiDem, int sucChua, String trangThai, String moTa) {
        ContentValues values = new ContentValues();
        values.put("SoPhong", soPhong);
        values.put("MaDM", maDM);
        values.put("Tang", tang);
        values.put("GiaMoiDem", giaMoiDem);
        values.put("SucChua", sucChua);
        values.put("TrangThai", trangThai);
        values.put("MoTa", moTa);
        return db.insert(TABLE_PHONG, null, values);
    }

    private long chenDichVuMau(SQLiteDatabase db, String tenDV, double donGia,
                               String donViTinh, String moTa) {
        ContentValues values = new ContentValues();
        values.put("TenDV", tenDV);
        values.put("DonGia", donGia);
        values.put("DonViTinh", donViTinh);
        values.put("MoTa", moTa);
        return db.insert(TABLE_DICH_VU, null, values);
    }
}

