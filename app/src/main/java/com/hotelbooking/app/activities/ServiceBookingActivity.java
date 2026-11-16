package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.SuDungDichVuAdapter;
import com.hotelbooking.app.database.DichVuDao;
import com.hotelbooking.app.database.DonDatPhongDao;
import com.hotelbooking.app.database.SuDungDichVuDao;
import com.hotelbooking.app.databinding.ActivityServiceBookingBinding;
import com.hotelbooking.app.databinding.DialogThemSuaDichVuBinding;
import com.hotelbooking.app.models.DichVu;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.utils.SessionManager;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;

public class ServiceBookingActivity extends AppCompatActivity {

    private ActivityServiceBookingBinding binding;
    private DichVuDao dichVuDao;
    private SuDungDichVuDao suDungDichVuDao;
    private DonDatPhongDao donDatPhongDao;
    private SuDungDichVuAdapter adapter;

    private int maDon;
    private String vaiTro;
    private List<DonDatPhong> danhSachDonChon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityServiceBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dichVuDao = new DichVuDao(this);
        suDungDichVuDao = new SuDungDichVuDao(this);
        donDatPhongDao = new DonDatPhongDao(this);
        SessionManager sessionManager = new SessionManager(this);

        // Nhận Bundle: MA_DON, VAI_TRO
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            maDon = bundle.getInt("MA_DON", 0);
            vaiTro = bundle.getString("VAI_TRO", sessionManager.layVaiTro());
        } else {
            vaiTro = sessionManager.layVaiTro();
        }

        // Nếu là Nhân viên hoặc Quản trị, cho phép thêm dịch vụ mới vào bảng DichVu
        if ("QuanTri".equals(vaiTro) || "NhanVien".equals(vaiTro)) {
            binding.btnThemDichVuDanhMuc.setVisibility(View.VISIBLE);
        }

        if (maDon <= 0) {
            thietLapSpinnerChonDon();
        } else {
            binding.layoutChonDonDichVu.setVisibility(View.GONE);
            binding.tvPhuDeServiceBooking.setText("Đơn đặt phòng #" + maDon + " • Vai trò: " + vaiTro);
        }

        binding.rvDichVuDaSuDung.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SuDungDichVuAdapter(new ArrayList<>(), sd -> {
            if (suDungDichVuDao.xoaSuDungDichVu(sd.getMaSD())) {
                donDatPhongDao.capNhatTongTien(maDon);
                taiDanhSachDichVuTheoDon();
                Toast.makeText(this, "Đã xóa dịch vụ khỏi đơn!", Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvDichVuDaSuDung.setAdapter(adapter);

        taiDanhSachDichVuSpinner();
        taiDanhSachDichVuTheoDon();

        binding.btnThemDichVuVaoDon.setOnClickListener(v -> xuLyThemDichVuVaoDon());
        binding.btnThemDichVuDanhMuc.setOnClickListener(v -> hienThiDialogThemDichVuDanhMuc());
        binding.btnHoanTatDichVu.setOnClickListener(v -> hoanTatVaTraKetQua());
    }

    private void thietLapSpinnerChonDon() {
        binding.layoutChonDonDichVu.setVisibility(View.VISIBLE);
        List<DonDatPhong> tatCa = donDatPhongDao.layTatCaDonDatPhong();
        danhSachDonChon = new ArrayList<>();
        List<String> nhanDon = new ArrayList<>();
        for (DonDatPhong d : tatCa) {
            if (!"Đã hủy".equals(d.getTrangThai())) {
                danhSachDonChon.add(d);
                nhanDon.add("Đơn #" + d.getMaDon() + " - Phòng " + d.getSoPhong() + " (" + d.getTenKhachHang() + ")");
            }
        }
        ArrayAdapter<String> donAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, nhanDon);
        donAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnChonDonDichVu.setAdapter(donAdapter);

        if (!danhSachDonChon.isEmpty()) {
            maDon = danhSachDonChon.get(0).getMaDon();
        }

        binding.spnChonDonDichVu.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                maDon = danhSachDonChon.get(position).getMaDon();
                binding.tvPhuDeServiceBooking.setText("Đơn đặt phòng #" + maDon + " • Vai trò: " + vaiTro);
                taiDanhSachDichVuTheoDon();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void taiDanhSachDichVuSpinner() {
        List<DichVu> dsDichVu = dichVuDao.layTatCaDichVu();
        ArrayAdapter<DichVu> dvAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, dsDichVu);
        dvAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnDanhSachDichVu.setAdapter(dvAdapter);
    }

    private void taiDanhSachDichVuTheoDon() {
        if (maDon <= 0) {
            return;
        }
        adapter.capNhatDanhSach(suDungDichVuDao.layDanhSachDichVuTheoDon(maDon));
        double tongTienDV = suDungDichVuDao.tinhTongTienDichVuTheoDon(maDon);
        binding.tvTongTienDichVuDon.setText("Tổng tiền dịch vụ của đơn #" + maDon + ": " + TienIch.dinhDangTien(tongTienDV));
    }

    private void xuLyThemDichVuVaoDon() {
        if (maDon <= 0) {
            Toast.makeText(this, "Vui lòng chọn đơn đặt phòng!", Toast.LENGTH_SHORT).show();
            return;
        }
        DichVu dvChon = (DichVu) binding.spnDanhSachDichVu.getSelectedItem();
        if (dvChon == null) {
            return;
        }
        String soLuongStr = binding.edtSoLuongDichVu.getText() != null
                ? binding.edtSoLuongDichVu.getText().toString().trim() : "1";
        int soLuong;
        try {
            soLuong = Integer.parseInt(soLuongStr);
        } catch (NumberFormatException e) {
            soLuong = 0;
        }
        if (soLuong <= 0) {
            Toast.makeText(this, "Số lượng dịch vụ phải lớn hơn 0!", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = suDungDichVuDao.themDichVuVaoDon(maDon, dvChon.getMaDV(), soLuong);
        if (id > 0) {
            donDatPhongDao.capNhatTongTien(maDon);
            taiDanhSachDichVuTheoDon();
            Toast.makeText(this, "Đã thêm " + dvChon.getTenDV() + " vào đơn #" + maDon, Toast.LENGTH_SHORT).show();
        }
    }

    private void hienThiDialogThemDichVuDanhMuc() {
        DialogThemSuaDichVuBinding dialogBinding = DialogThemSuaDichVuBinding.inflate(getLayoutInflater());
        new AlertDialog.Builder(this)
                .setTitle("Thêm dịch vụ khách sạn mới")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("LƯU DỊCH VỤ", (dialog, which) -> {
                    String tenDV = dialogBinding.edtTenDVDMDialog.getText() != null
                            ? dialogBinding.edtTenDVDMDialog.getText().toString().trim() : "";
                    String donGiaStr = dialogBinding.edtDonGiaDVDMDialog.getText() != null
                            ? dialogBinding.edtDonGiaDVDMDialog.getText().toString().trim() : "";
                    String dvt = dialogBinding.edtDonViTinhDVDMDialog.getText() != null
                            ? dialogBinding.edtDonViTinhDVDMDialog.getText().toString().trim() : "";
                    String moTa = dialogBinding.edtMoTaDVDMDialog.getText() != null
                            ? dialogBinding.edtMoTaDVDMDialog.getText().toString().trim() : "";

                    if (tenDV.isEmpty() || donGiaStr.isEmpty() || dvt.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đủ tên, đơn giá và đơn vị tính!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double donGia = Double.parseDouble(donGiaStr);
                        if (dichVuDao.themDichVu(new DichVu(tenDV, donGia, dvt, moTa)) > 0) {
                            Toast.makeText(this, "Đã thêm dịch vụ: " + tenDV, Toast.LENGTH_SHORT).show();
                            taiDanhSachDichVuSpinner();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Đơn giá không hợp lệ!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void hoanTatVaTraKetQua() {
        double tongTienDV = 0;
        if (maDon > 0) {
            tongTienDV = suDungDichVuDao.tinhTongTienDichVuTheoDon(maDon);
            donDatPhongDao.capNhatTongTien(maDon);
        }
        // Trả lại TONG_TIEN_DV qua setResult cho MyBookingsActivity
        Intent data = new Intent();
        data.putExtra("MA_DON", maDon);
        data.putExtra("TONG_TIEN_DV", tongTienDV);
        setResult(RESULT_OK, data);
        finish();
    }
}

