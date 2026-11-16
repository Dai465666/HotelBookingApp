package com.hotelbooking.app.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.PhongQuanLyAdapter;
import com.hotelbooking.app.database.DanhMucDao;
import com.hotelbooking.app.database.PhongDao;
import com.hotelbooking.app.databinding.ActivityRoomManagerBinding;
import com.hotelbooking.app.databinding.DialogThemSuaPhongBinding;
import com.hotelbooking.app.models.DanhMuc;
import com.hotelbooking.app.models.Phong;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoomManagerActivity extends AppCompatActivity {

    private ActivityRoomManagerBinding binding;
    private PhongDao phongDao;
    private DanhMucDao danhMucDao;
    private PhongQuanLyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoomManagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        phongDao = new PhongDao(this);
        danhMucDao = new DanhMucDao(this);

        binding.rvQuanLyPhong.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PhongQuanLyAdapter(new ArrayList<>(), new PhongQuanLyAdapter.OnPhongQLActionListener() {
            @Override
            public void onSuaPhong(Phong phong) {
                hienThiDialogThemSuaPhong(phong);
            }

            @Override
            public void onXoaPhong(Phong phong) {
                xacNhanXoaPhong(phong);
            }
        });
        binding.rvQuanLyPhong.setAdapter(adapter);

        taiDanhSachPhong();

        binding.btnMoDialogThemPhong.setOnClickListener(v -> hienThiDialogThemSuaPhong(null));
        binding.btnQuayLaiTuRoomManager.setOnClickListener(v -> finish());
    }

    private void taiDanhSachPhong() {
        adapter.capNhatDanhSach(phongDao.layTatCaPhong());
    }

    private void hienThiDialogThemSuaPhong(Phong phongSua) {
        DialogThemSuaPhongBinding dialogBinding = DialogThemSuaPhongBinding.inflate(getLayoutInflater());

        List<DanhMuc> dsDanhMuc = danhMucDao.layTatCaDanhMuc();
        ArrayAdapter<DanhMuc> dmAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, dsDanhMuc);
        dmAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spnDanhMucPhongDialogQL.setAdapter(dmAdapter);

        List<String> dsTrangThai = Arrays.asList("Trống", "Đã đặt", "Đang ở", "Bảo trì");
        ArrayAdapter<String> ttAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, dsTrangThai);
        ttAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spnTrangThaiPhongDialogQL.setAdapter(ttAdapter);

        if (phongSua != null) {
            dialogBinding.edtSoPhongDialogQL.setText(phongSua.getSoPhong());
            dialogBinding.edtTangPhongDialogQL.setText(String.valueOf(phongSua.getTang()));
            dialogBinding.edtSucChuaPhongDialogQL.setText(String.valueOf(phongSua.getSucChua()));
            dialogBinding.edtGiaMoiDemDialogQL.setText(String.valueOf((long) phongSua.getGiaMoiDem()));
            dialogBinding.edtMoTaPhongDialogQL.setText(phongSua.getMoTa());

            for (int i = 0; i < dsDanhMuc.size(); i++) {
                if (dsDanhMuc.get(i).getMaDM() == phongSua.getMaDM()) {
                    dialogBinding.spnDanhMucPhongDialogQL.setSelection(i);
                    break;
                }
            }
            int idxTT = dsTrangThai.indexOf(phongSua.getTrangThai());
            if (idxTT >= 0) {
                dialogBinding.spnTrangThaiPhongDialogQL.setSelection(idxTT);
            }
        } else {
            dialogBinding.edtTangPhongDialogQL.setText("1");
            dialogBinding.edtSucChuaPhongDialogQL.setText("2");
            dialogBinding.edtGiaMoiDemDialogQL.setText("500000");
        }

        new AlertDialog.Builder(this)
                .setTitle(phongSua == null ? "Thêm phòng mới" : "Cập nhật Phòng " + phongSua.getSoPhong())
                .setView(dialogBinding.getRoot())
                .setPositiveButton("LƯU", (dialog, which) -> luuPhongTuDialog(phongSua, dialogBinding))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void luuPhongTuDialog(Phong phongSua, DialogThemSuaPhongBinding dialogBinding) {
        String soPhong = dialogBinding.edtSoPhongDialogQL.getText() != null
                ? dialogBinding.edtSoPhongDialogQL.getText().toString().trim() : "";
        String tangStr = dialogBinding.edtTangPhongDialogQL.getText() != null
                ? dialogBinding.edtTangPhongDialogQL.getText().toString().trim() : "1";
        String sucChuaStr = dialogBinding.edtSucChuaPhongDialogQL.getText() != null
                ? dialogBinding.edtSucChuaPhongDialogQL.getText().toString().trim() : "2";
        String giaStr = dialogBinding.edtGiaMoiDemDialogQL.getText() != null
                ? dialogBinding.edtGiaMoiDemDialogQL.getText().toString().trim() : "0";
        String moTa = dialogBinding.edtMoTaPhongDialogQL.getText() != null
                ? dialogBinding.edtMoTaPhongDialogQL.getText().toString().trim() : "";

        if (soPhong.isEmpty() || giaStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ số phòng và giá mỗi đêm!", Toast.LENGTH_SHORT).show();
            return;
        }

        DanhMuc dmChon = (DanhMuc) dialogBinding.spnDanhMucPhongDialogQL.getSelectedItem();
        int maDM = dmChon != null ? dmChon.getMaDM() : 1;
        String trangThai = (String) dialogBinding.spnTrangThaiPhongDialogQL.getSelectedItem();

        int tang;
        int sucChua;
        double giaMoiDem;
        try {
            tang = Integer.parseInt(tangStr);
            sucChua = Integer.parseInt(sucChuaStr);
            giaMoiDem = Double.parseDouble(giaStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Thông số tầng, sức chứa hoặc giá không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phongSua == null) {
            Phong phongMoi = new Phong(soPhong, maDM, tang, giaMoiDem, sucChua, trangThai, moTa);
            long id = phongDao.themPhong(phongMoi);
            if (id > 0) {
                Toast.makeText(this, "Đã thêm Phòng " + soPhong + " thành công!", Toast.LENGTH_SHORT).show();
                taiDanhSachPhong();
            } else {
                Toast.makeText(this, "Số phòng đã tồn tại hoặc dữ liệu không hợp lệ!", Toast.LENGTH_SHORT).show();
            }
        } else {
            phongSua.setSoPhong(soPhong);
            phongSua.setMaDM(maDM);
            phongSua.setTang(tang);
            phongSua.setSucChua(sucChua);
            phongSua.setGiaMoiDem(giaMoiDem);
            phongSua.setTrangThai(trangThai);
            phongSua.setMoTa(moTa);

            if (phongDao.suaPhong(phongSua)) {
                Toast.makeText(this, "Đã cập nhật Phòng " + soPhong, Toast.LENGTH_SHORT).show();
                taiDanhSachPhong();
            } else {
                Toast.makeText(this, "Cập nhật thất bại (Kiểm tra trùng số phòng)!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void xacNhanXoaPhong(Phong phong) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa phòng")
                .setMessage("Bạn có chắc chắn muốn xóa Phòng " + phong.getSoPhong() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (phongDao.xoaPhong(phong.getMaPhong())) {
                        Toast.makeText(this, "Đã xóa Phòng " + phong.getSoPhong(), Toast.LENGTH_SHORT).show();
                        taiDanhSachPhong();
                    } else {
                        Toast.makeText(this,
                                "Không thể xóa phòng đã phát sinh đơn đặt phòng!",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}

