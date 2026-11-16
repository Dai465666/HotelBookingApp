package com.hotelbooking.app.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.DanhMucAdapter;
import com.hotelbooking.app.database.DanhMucDao;
import com.hotelbooking.app.databinding.ActivityCategoryManagerBinding;
import com.hotelbooking.app.models.DanhMuc;

import java.util.ArrayList;
import java.util.List;

public class CategoryManagerActivity extends AppCompatActivity {

    private ActivityCategoryManagerBinding binding;
    private DanhMucDao danhMucDao;
    private DanhMucAdapter adapter;
    private int maDMDangSua = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryManagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        danhMucDao = new DanhMucDao(this);

        binding.rvDanhMuc.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DanhMucAdapter(new ArrayList<>(), new DanhMucAdapter.OnDanhMucActionListener() {
            @Override
            public void onSuaDanhMuc(DanhMuc danhMuc) {
                maDMDangSua = danhMuc.getMaDM();
                binding.edtTenDanhMuc.setText(danhMuc.getTenDM());
                binding.edtMoTaDanhMuc.setText(danhMuc.getMoTa());
                binding.btnLuuDanhMuc.setText("CẬP NHẬT (#" + maDMDangSua + ")");
            }

            @Override
            public void onXoaDanhMuc(DanhMuc danhMuc) {
                xacNhanXoaDanhMuc(danhMuc);
            }
        });
        binding.rvDanhMuc.setAdapter(adapter);

        taiDanhSachDanhMuc();

        binding.btnLuuDanhMuc.setOnClickListener(v -> luuThongTinDanhMuc());
        binding.btnLamMoiDanhMuc.setOnClickListener(v -> datLaiForm());
        binding.btnQuayLaiTuCategory.setOnClickListener(v -> finish());
    }

    private void taiDanhSachDanhMuc() {
        List<DanhMuc> danhSach = danhMucDao.layTatCaDanhMuc();
        adapter.capNhatDanhSach(danhSach);
    }

    private void luuThongTinDanhMuc() {
        String tenDM = binding.edtTenDanhMuc.getText() != null
                ? binding.edtTenDanhMuc.getText().toString().trim() : "";
        String moTa = binding.edtMoTaDanhMuc.getText() != null
                ? binding.edtMoTaDanhMuc.getText().toString().trim() : "";

        if (tenDM.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên danh mục phòng!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (maDMDangSua == -1) {
            long id = danhMucDao.themDanhMuc(new DanhMuc(tenDM, moTa));
            if (id > 0) {
                Toast.makeText(this, "Đã thêm danh mục mới!", Toast.LENGTH_SHORT).show();
                datLaiForm();
                taiDanhSachDanhMuc();
            } else {
                Toast.makeText(this, "Không thể thêm danh mục!", Toast.LENGTH_SHORT).show();
            }
        } else {
            boolean ok = danhMucDao.suaDanhMuc(new DanhMuc(maDMDangSua, tenDM, moTa));
            if (ok) {
                Toast.makeText(this, "Đã cập nhật danh mục #" + maDMDangSua, Toast.LENGTH_SHORT).show();
                datLaiForm();
                taiDanhSachDanhMuc();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void xacNhanXoaDanhMuc(DanhMuc danhMuc) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa danh mục")
                .setMessage("Bạn có chắc muốn xóa danh mục '" + danhMuc.getTenDM() + "'?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (danhMucDao.xoaDanhMuc(danhMuc.getMaDM())) {
                        Toast.makeText(this, "Đã xóa danh mục!", Toast.LENGTH_SHORT).show();
                        datLaiForm();
                        taiDanhSachDanhMuc();
                    } else {
                        Toast.makeText(this,
                                "Không thể xóa: Đang có phòng thuộc danh mục này (Ràng buộc khóa ngoại)!",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void datLaiForm() {
        maDMDangSua = -1;
        binding.edtTenDanhMuc.setText("");
        binding.edtMoTaDanhMuc.setText("");
        binding.btnLuuDanhMuc.setText("THÊM DANH MỤC");
    }
}

