package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotelbooking.app.database.NguoiDungDao;
import com.hotelbooking.app.databinding.ActivityRegisterBinding;
import com.hotelbooking.app.models.NguoiDung;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private NguoiDungDao nguoiDungDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nguoiDungDao = new NguoiDungDao(this);

        binding.btnDangKy.setOnClickListener(v -> xuLyDangKyTaiKhoan());
        binding.btnQuayLaiDangNhap.setOnClickListener(v -> finish());
    }

    private void xuLyDangKyTaiKhoan() {
        String tenDangNhap = layChuoi(binding.edtTenDangNhapDK.getText());
        String hoTen = layChuoi(binding.edtHoTenDK.getText());
        String soDienThoai = layChuoi(binding.edtSoDienThoaiDK.getText());
        String email = layChuoi(binding.edtEmailDK.getText());
        String matKhau = layChuoi(binding.edtMatKhauDK.getText());
        String xacNhanMatKhau = layChuoi(binding.edtXacNhanMatKhauDK.getText());

        if (tenDangNhap.isEmpty() || hoTen.isEmpty() || soDienThoai.isEmpty() || matKhau.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ các trường bắt buộc (*)!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (matKhau.length() < 6) {
            Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!matKhau.equals(xacNhanMatKhau)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nguoiDungDao.kiemTraTenDangNhapTonTai(tenDangNhap)) {
            Toast.makeText(this, "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!", Toast.LENGTH_SHORT).show();
            return;
        }

        NguoiDung khachHangMoi = new NguoiDung(
                tenDangNhap,
                matKhau,
                hoTen,
                soDienThoai,
                email,
                "KhachHang"
        );

        long maND = nguoiDungDao.themNguoiDung(khachHangMoi);
        if (maND > 0) {
            // Trả lại tenDangNhap cho LoginActivity bằng setResult()
            Intent resultIntent = new Intent();
            resultIntent.putExtra("tenDangNhap", tenDangNhap);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Đăng ký thất bại, vui lòng thử lại!", Toast.LENGTH_SHORT).show();
        }
    }

    private String layChuoi(CharSequence cs) {
        return cs != null ? cs.toString().trim() : "";
    }
}

