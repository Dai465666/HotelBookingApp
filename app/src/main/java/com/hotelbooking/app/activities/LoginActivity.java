package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.hotelbooking.app.database.NguoiDungDao;
import com.hotelbooking.app.databinding.ActivityLoginBinding;
import com.hotelbooking.app.models.NguoiDung;
import com.hotelbooking.app.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private NguoiDungDao nguoiDungDao;
    private SessionManager sessionManager;

    private final ActivityResultLauncher<Intent> dangKyLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String tenDangNhapMoi = result.getData().getStringExtra("tenDangNhap");
                    if (tenDangNhapMoi != null) {
                        binding.edtTenDangNhap.setText(tenDangNhapMoi);
                        binding.edtMatKhau.requestFocus();
                        Toast.makeText(this, "Đăng ký thành công! Vui lòng nhập mật khẩu để đăng nhập.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nguoiDungDao = new NguoiDungDao(this);
        sessionManager = new SessionManager(this);

        thietLapSuKien();
    }

    private void thietLapSuKien() {
        binding.btnDangNhap.setOnClickListener(v -> xuLyDangNhap());

        binding.btnChuyenDangKy.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            dangKyLauncher.launch(intent);
        });

        // Các nút chọn nhanh tài khoản mẫu để thuận tiện kiểm thử đồ án
        binding.btnMauKhachHang.setOnClickListener(v -> {
            binding.edtTenDangNhap.setText("customer");
            binding.edtMatKhau.setText("123456");
        });

        binding.btnMauNhanVien.setOnClickListener(v -> {
            binding.edtTenDangNhap.setText("staff");
            binding.edtMatKhau.setText("123456");
        });

        binding.btnMauQuanTri.setOnClickListener(v -> {
            binding.edtTenDangNhap.setText("admin");
            binding.edtMatKhau.setText("admin123");
        });
    }

    private void xuLyDangNhap() {
        String tenDangNhap = binding.edtTenDangNhap.getText() != null
                ? binding.edtTenDangNhap.getText().toString().trim() : "";
        String matKhau = binding.edtMatKhau.getText() != null
                ? binding.edtMatKhau.getText().toString().trim() : "";

        if (tenDangNhap.isEmpty() || matKhau.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        NguoiDung nguoiDung = nguoiDungDao.kiemTraDangNhap(tenDangNhap, matKhau);
        if (nguoiDung == null) {
            Toast.makeText(this, "Sai tên đăng nhập hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.luuPhienDangNhap(
                nguoiDung.getMaND(),
                nguoiDung.getTenDangNhap(),
                nguoiDung.getHoTen(),
                nguoiDung.getVaiTro()
        );

        Toast.makeText(this, "Đăng nhập thành công: " + nguoiDung.getHoTen(), Toast.LENGTH_SHORT).show();

        // Explicit Intent: LoginActivity -> HomeActivity kèm Bundle MA_ND, VAI_TRO
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        Bundle bundle = new Bundle();
        bundle.putInt("MA_ND", nguoiDung.getMaND());
        bundle.putString("VAI_TRO", nguoiDung.getVaiTro());
        intent.putExtras(bundle);
        startActivity(intent);
        finish();
    }
}

