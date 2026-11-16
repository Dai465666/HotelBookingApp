package com.hotelbooking.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.DanhGiaAdapter;
import com.hotelbooking.app.database.DanhGiaDao;
import com.hotelbooking.app.database.PhongDao;
import com.hotelbooking.app.databinding.ActivityReviewRoomBinding;
import com.hotelbooking.app.models.DanhGia;
import com.hotelbooking.app.models.Phong;
import com.hotelbooking.app.utils.SessionManager;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReviewRoomActivity extends AppCompatActivity {

    private ActivityReviewRoomBinding binding;
    private DanhGiaDao danhGiaDao;
    private PhongDao phongDao;
    private DanhGiaAdapter adapter;

    private int maPhong;
    private int maDon;
    private int maND;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReviewRoomBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        danhGiaDao = new DanhGiaDao(this);
        phongDao = new PhongDao(this);
        SessionManager sessionManager = new SessionManager(this);

        // Nhận Bundle: MA_PHONG, MA_DON, MA_ND
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            maPhong = bundle.getInt("MA_PHONG", 0);
            maDon = bundle.getInt("MA_DON", 0);
            maND = bundle.getInt("MA_ND", sessionManager.layMaND());
        }

        Phong phong = phongDao.layPhongTheoMa(maPhong);
        if (phong != null) {
            binding.tvTieuDeDanhGiaPhong.setText("ĐÁNH GIÁ PHÒNG " + phong.getSoPhong()
                    + (phong.getTenDM() != null ? " (" + phong.getTenDM() + ")" : ""));
        }

        // Chỉ cho phép gửi đánh giá nếu có maDon > 0 và đơn đó chưa được đánh giá
        if (maDon <= 0 || danhGiaDao.kiemTraDonDaDanhGia(maDon)) {
            binding.cardFormGuiDanhGia.setVisibility(View.GONE);
        } else {
            binding.cardFormGuiDanhGia.setVisibility(View.VISIBLE);
        }

        binding.rvDanhSachDanhGia.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DanhGiaAdapter(new ArrayList<>());
        binding.rvDanhSachDanhGia.setAdapter(adapter);

        taiDanhSachDanhGia();

        binding.btnGuiDanhGia.setOnClickListener(v -> xuLyGuiDanhGia());
        binding.btnQuayLaiTuReview.setOnClickListener(v -> finish());
    }

    private void taiDanhSachDanhGia() {
        List<DanhGia> danhSach = danhGiaDao.layDanhGiaTheoPhong(maPhong);
        adapter.capNhatDanhSach(danhSach);
        binding.tvChuaCoDanhGia.setVisibility(danhSach.isEmpty() ? View.VISIBLE : View.GONE);

        float trungBinh = danhGiaDao.tinhTrungBinhSaoTheoPhong(maPhong);
        if (danhSach.isEmpty()) {
            binding.tvDiemTrungBinhPhong.setText("Chưa có lượt đánh giá");
        } else {
            binding.tvDiemTrungBinhPhong.setText(String.format(Locale.getDefault(),
                    "Điểm trung bình: %.1f / 5.0 sao (%d đánh giá)", trungBinh, danhSach.size()));
        }
    }

    private void xuLyGuiDanhGia() {
        int soSao = Math.max(1, Math.min(5, Math.round(binding.ratingBarDanhGia.getRating())));
        String noiDung = binding.edtNoiDungDanhGia.getText() != null
                ? binding.edtNoiDungDanhGia.getText().toString().trim() : "";

        if (noiDung.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập nhận xét đánh giá của bạn!", Toast.LENGTH_SHORT).show();
            return;
        }

        DanhGia danhGia = new DanhGia(
                maDon,
                maND,
                maPhong,
                soSao,
                noiDung,
                TienIch.layNgayHienTai()
        );

        long maDG = danhGiaDao.themDanhGia(danhGia);
        if (maDG > 0) {
            Toast.makeText(this, "Cảm ơn bạn đã gửi đánh giá!", Toast.LENGTH_SHORT).show();
            binding.cardFormGuiDanhGia.setVisibility(View.GONE);
            taiDanhSachDanhGia();
            setResult(RESULT_OK);
        } else {
            Toast.makeText(this, "Đơn đặt phòng này đã được đánh giá trước đó!", Toast.LENGTH_SHORT).show();
        }
    }
}

