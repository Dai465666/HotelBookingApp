package com.hotelbooking.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.hotelbooking.app.adapters.NguoiDungAdapter;
import com.hotelbooking.app.database.NguoiDungDao;
import com.hotelbooking.app.databinding.ActivityCustomerManagerBinding;
import com.hotelbooking.app.databinding.DialogThemNhanVienBinding;
import com.hotelbooking.app.models.NguoiDung;

import java.util.ArrayList;
import java.util.List;

public class CustomerManagerActivity extends AppCompatActivity {

    private ActivityCustomerManagerBinding binding;
    private NguoiDungDao nguoiDungDao;
    private NguoiDungAdapter adapter;
    private int tabHienTai = 0; // 0: Khách hàng, 1: Nhân viên

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerManagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nguoiDungDao = new NguoiDungDao(this);

        binding.rvDanhSachNguoiDung.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NguoiDungAdapter(new ArrayList<>(), this::xacNhanXoaNguoiDung);
        binding.rvDanhSachNguoiDung.setAdapter(adapter);

        // Quản lý 2 tab: Tab 1 (Danh sách Khách hàng), Tab 2 (Danh sách & Thêm tài khoản Nhân viên)
        binding.tabLayoutNguoiDung.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                tabHienTai = tab.getPosition();
                binding.btnThemNhanVienMoi.setVisibility(tabHienTai == 1 ? View.VISIBLE : View.GONE);
                taiDanhSachTheoTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        binding.btnThemNhanVienMoi.setOnClickListener(v -> hienThiDialogThemNhanVien());
        binding.btnQuayLaiTuCustomerManager.setOnClickListener(v -> finish());

        taiDanhSachTheoTab();
    }

    private void taiDanhSachTheoTab() {
        List<NguoiDung> danhSach;
        if (tabHienTai == 0) {
            danhSach = nguoiDungDao.layDanhSachKhachHang();
        } else {
            danhSach = nguoiDungDao.layDanhSachNhanVien();
        }
        adapter.capNhatDanhSach(danhSach);
        binding.tvTrongNguoiDung.setVisibility(danhSach.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void hienThiDialogThemNhanVien() {
        DialogThemNhanVienBinding dialogBinding = DialogThemNhanVienBinding.inflate(getLayoutInflater());
        new AlertDialog.Builder(this)
                .setTitle("Thêm tài khoản Nhân viên mới")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("TẠO TÀI KHOẢN", (dialog, which) -> {
                    String tenDN = layChuoi(dialogBinding.edtTenDangNhapNVDialog.getText());
                    String matKhau = layChuoi(dialogBinding.edtMatKhauNVDialog.getText());
                    String hoTen = layChuoi(dialogBinding.edtHoTenNVDialog.getText());
                    String sdt = layChuoi(dialogBinding.edtSoDienThoaiNVDialog.getText());
                    String email = layChuoi(dialogBinding.edtEmailNVDialog.getText());

                    if (tenDN.isEmpty() || matKhau.isEmpty() || hoTen.isEmpty() || sdt.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin nhân viên (*)!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    NguoiDung nvMoi = new NguoiDung(tenDN, matKhau, hoTen, sdt, email, "NhanVien");
                    long id = nguoiDungDao.themNguoiDung(nvMoi);
                    if (id > 0) {
                        Toast.makeText(this, "Đã thêm tài khoản nhân viên: " + hoTen, Toast.LENGTH_SHORT).show();
                        taiDanhSachTheoTab();
                    } else {
                        Toast.makeText(this, "Tên đăng nhập đã tồn tại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void xacNhanXoaNguoiDung(NguoiDung nd) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa tài khoản")
                .setMessage("Bạn có chắc muốn xóa tài khoản '" + nd.getHoTen() + "' (@" + nd.getTenDangNhap() + ")?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (nguoiDungDao.xoaNguoiDung(nd.getMaND())) {
                        Toast.makeText(this, "Đã xóa tài khoản!", Toast.LENGTH_SHORT).show();
                        taiDanhSachTheoTab();
                    } else {
                        Toast.makeText(this, "Không thể xóa tài khoản!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private String layChuoi(CharSequence cs) {
        return cs != null ? cs.toString().trim() : "";
    }
}

