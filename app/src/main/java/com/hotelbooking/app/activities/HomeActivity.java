package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.hotelbooking.app.database.NguoiDungDao;
import com.hotelbooking.app.databinding.ActivityHomeBinding;
import com.hotelbooking.app.models.NguoiDung;
import com.hotelbooking.app.utils.SessionManager;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private SessionManager sessionManager;
    private NguoiDungDao nguoiDungDao;
    private int maND;
    private String vaiTro;

    // Nhận kết quả cập nhật thông tin cá nhân từ ProfileActivity qua setResult()
    private final ActivityResultLauncher<Intent> capNhatHoSoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    hienThiThongTinNguoiDung();
                    Toast.makeText(this, "Đã đồng bộ thông tin cá nhân mới nhất!", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        nguoiDungDao = new NguoiDungDao(this);

        // Nhận Bundle MA_ND và VAI_TRO từ LoginActivity
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("MA_ND")) {
            maND = extras.getInt("MA_ND", sessionManager.layMaND());
            vaiTro = extras.getString("VAI_TRO", sessionManager.layVaiTro());
        } else {
            maND = sessionManager.layMaND();
            vaiTro = sessionManager.layVaiTro();
        }

        hienThiThongTinNguoiDung();
        phanQuyenGiaoDienTheoVaiTro();
        thietLapSuKienDieuHuong();
    }

    private void hienThiThongTinNguoiDung() {
        NguoiDung nd = nguoiDungDao.layNguoiDungTheoMa(maND);
        String hoTen = (nd != null) ? nd.getHoTen() : sessionManager.layHoTen();
        binding.tvXinChao.setText("Xin chào, " + hoTen);

        String tenVaiTroTiengViet;
        if ("QuanTri".equals(vaiTro)) {
            tenVaiTroTiengViet = "Quản trị viên (Admin)";
        } else if ("NhanVien".equals(vaiTro)) {
            tenVaiTroTiengViet = "Nhân viên lễ tân";
        } else {
            tenVaiTroTiengViet = "Khách hàng";
        }
        binding.tvVaiTroHienThi.setText("Vai trò: " + tenVaiTroTiengViet);
    }

    /**
     * Phân quyền Menu chức năng theo VAI_TRO đúng chuẩn Chương 1:
     * - KhachHang: Mở tìm kiếm, danh sách phòng, phòng đã đặt, thông tin cá nhân.
     * - NhanVien: Quản lý đơn đặt phòng, dịch vụ, thông tin cá nhân.
     * - QuanTri: Toàn quyền quản trị danh mục, phòng, dịch vụ, khách hàng & nhân viên, đơn đặt phòng, thống kê.
     */
    private void phanQuyenGiaoDienTheoVaiTro() {
        if ("KhachHang".equals(vaiTro)) {
            binding.layoutMenuKhachHang.setVisibility(View.VISIBLE);
            binding.layoutMenuNghiepVu.setVisibility(View.GONE);
            binding.layoutMenuQuanTri.setVisibility(View.GONE);
        } else if ("NhanVien".equals(vaiTro)) {
            binding.layoutMenuKhachHang.setVisibility(View.GONE);
            binding.layoutMenuNghiepVu.setVisibility(View.VISIBLE);
            binding.layoutMenuQuanTri.setVisibility(View.GONE);
        } else if ("QuanTri".equals(vaiTro)) {
            binding.layoutMenuKhachHang.setVisibility(View.GONE);
            binding.layoutMenuNghiepVu.setVisibility(View.VISIBLE);
            binding.layoutMenuQuanTri.setVisibility(View.VISIBLE);
        }
    }

    private void thietLapSuKienDieuHuong() {
        // Nhóm chức năng Khách hàng
        binding.btnTimKiemPhong.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SearchRoomActivity.class);
            startActivity(intent);
        });

        binding.btnDanhSachPhong.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RoomListActivity.class);
            startActivity(intent);
        });

        binding.btnDonDatPhongCuaToi.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MyBookingsActivity.class);
            startActivity(intent);
        });

        // Nhóm chức năng Nhân viên & Quản trị
        binding.btnQuanLyDonDatPhong.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BookingManagerActivity.class);
            startActivity(intent);
        });

        binding.btnQuanLyDichVuDon.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ServiceBookingActivity.class);
            Bundle bundle = new Bundle();
            bundle.putInt("MA_DON", 0);
            bundle.putString("VAI_TRO", vaiTro);
            intent.putExtras(bundle);
            startActivity(intent);
        });

        // Nhóm chức năng Quản trị viên (Admin)
        binding.btnQuanLyDanhMuc.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CategoryManagerActivity.class);
            startActivity(intent);
        });

        binding.btnQuanLyPhong.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RoomManagerActivity.class);
            startActivity(intent);
        });

        binding.btnQuanLyKhachHangNhanVien.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CustomerManagerActivity.class);
            startActivity(intent);
        });

        binding.btnThongKeDoanhThu.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });

        // Hồ sơ cá nhân & Đăng xuất
        binding.btnThongTinCaNhan.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("MA_ND", maND);
            capNhatHoSoLauncher.launch(intent);
        });

        binding.btnDangXuat.setOnClickListener(v -> {
            sessionManager.dangXuat();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}

