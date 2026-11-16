package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotelbooking.app.database.NguoiDungDao;
import com.hotelbooking.app.databinding.ActivityProfileBinding;
import com.hotelbooking.app.models.NguoiDung;
import com.hotelbooking.app.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private NguoiDungDao nguoiDungDao;
    private SessionManager sessionManager;
    private int maND;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nguoiDungDao = new NguoiDungDao(this);
        sessionManager = new SessionManager(this);

        maND = getIntent().getIntExtra("MA_ND", sessionManager.layMaND());

        hienThiThongTinHienTai();

        binding.btnCapNhatThongTin.setOnClickListener(v -> xuLyCapNhatThongTin());
        binding.btnDoiMatKhau.setOnClickListener(v -> xuLyDoiMatKhau());
        binding.btnQuayLaiTuProfile.setOnClickListener(v -> finish());
    }

    private void hienThiThongTinHienTai() {
        NguoiDung nd = nguoiDungDao.layNguoiDungTheoMa(maND);
        if (nd != null) {
            binding.tvTenDangNhapHoSo.setText("Tài khoản: @" + nd.getTenDangNhap() + " • Vai trò: " + nd.getVaiTro());
            binding.edtHoTenHoSo.setText(nd.getHoTen());
            binding.edtSoDienThoaiHoSo.setText(nd.getSoDienThoai());
            binding.edtEmailHoSo.setText(nd.getEmail());
        }
    }

    private void xuLyCapNhatThongTin() {
        String hoTen = binding.edtHoTenHoSo.getText() != null
                ? binding.edtHoTenHoSo.getText().toString().trim() : "";
        String soDienThoai = binding.edtSoDienThoaiHoSo.getText() != null
                ? binding.edtSoDienThoaiHoSo.getText().toString().trim() : "";
        String email = binding.edtEmailHoSo.getText() != null
                ? binding.edtEmailHoSo.getText().toString().trim() : "";

        if (hoTen.isEmpty() || soDienThoai.isEmpty()) {
            Toast.makeText(this, "Họ tên và số điện thoại không được để trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nguoiDungDao.capNhatThongTinCaNhan(maND, hoTen, soDienThoai, email)) {
            sessionManager.capNhatHoTen(hoTen);
            Toast.makeText(this, "Cập nhật thông tin cá nhân thành công!", Toast.LENGTH_SHORT).show();

            // ProfileActivity -> HomeActivity: setResult() trả kết quả cập nhật họ tên, SĐT, email
            Intent result = new Intent();
            result.putExtra("HO_TEN_MOI", hoTen);
            setResult(RESULT_OK, result);
        } else {
            Toast.makeText(this, "Không thể cập nhật thông tin!", Toast.LENGTH_SHORT).show();
        }
    }

    private void xuLyDoiMatKhau() {
        String matKhauCu = binding.edtMatKhauCuHoSo.getText() != null
                ? binding.edtMatKhauCuHoSo.getText().toString().trim() : "";
        String matKhauMoi = binding.edtMatKhauMoiHoSo.getText() != null
                ? binding.edtMatKhauMoiHoSo.getText().toString().trim() : "";
        String xacNhanMoi = binding.edtXacNhanMatKhauMoiHoSo.getText() != null
                ? binding.edtXacNhanMatKhauMoiHoSo.getText().toString().trim() : "";

        if (matKhauCu.isEmpty() || matKhauMoi.isEmpty() || xacNhanMoi.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ mật khẩu hiện tại và mật khẩu mới!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (matKhauMoi.length() < 6) {
            Toast.makeText(this, "Mật khẩu mới phải từ 6 ký tự trở lên!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!matKhauMoi.equals(xacNhanMoi)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nguoiDungDao.doiMatKhau(maND, matKhauCu, matKhauMoi)) {
            Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
            binding.edtMatKhauCuHoSo.setText("");
            binding.edtMatKhauMoiHoSo.setText("");
            binding.edtXacNhanMatKhauMoiHoSo.setText("");
            setResult(RESULT_OK);
        } else {
            Toast.makeText(this, "Mật khẩu hiện tại không chính xác!", Toast.LENGTH_SHORT).show();
        }
    }
}

