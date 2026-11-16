package com.hotelbooking.app.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.TopPhongAdapter;
import com.hotelbooking.app.database.ThongKeDao;
import com.hotelbooking.app.databinding.ActivityStatisticsBinding;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private ActivityStatisticsBinding binding;
    private ThongKeDao thongKeDao;
    private TopPhongAdapter adapter;

    private final List<Integer> dsGiaTriThang = new ArrayList<>();
    private final List<Integer> dsGiaTriNam = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatisticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        thongKeDao = new ThongKeDao(this);

        binding.rvTopPhongThongKe.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TopPhongAdapter(new ArrayList<>());
        binding.rvTopPhongThongKe.setAdapter(adapter);

        thietLapBoLocThangNam();
        taiDuLieuThongKe();

        binding.btnLocThongKe.setOnClickListener(v -> taiDuLieuThongKe());
        binding.btnQuayLaiTuStatistics.setOnClickListener(v -> finish());
    }

    private void thietLapBoLocThangNam() {
        List<String> nhanThang = new ArrayList<>();
        nhanThang.add("Tất cả các tháng");
        dsGiaTriThang.add(0);
        for (int m = 1; m <= 12; m++) {
            nhanThang.add("Tháng " + m);
            dsGiaTriThang.add(m);
        }
        ArrayAdapter<String> thangAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, nhanThang);
        thangAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnThangThongKe.setAdapter(thangAdapter);

        int namHienTai = Calendar.getInstance().get(Calendar.YEAR);
        List<String> nhanNam = new ArrayList<>();
        nhanNam.add("Tất cả các năm");
        dsGiaTriNam.add(0);
        for (int y = namHienTai; y >= namHienTai - 4; y--) {
            nhanNam.add("Năm " + y);
            dsGiaTriNam.add(y);
        }
        ArrayAdapter<String> namAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, nhanNam);
        namAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnNamThongKe.setAdapter(namAdapter);

        // Mặc định chọn năm hiện tại
        binding.spnNamThongKe.setSelection(1);
    }

    private void taiDuLieuThongKe() {
        int thang = dsGiaTriThang.get(binding.spnThangThongKe.getSelectedItemPosition());
        int nam = dsGiaTriNam.get(binding.spnNamThongKe.getSelectedItemPosition());

        double tongDoanhThu = thongKeDao.tinhTongDoanhThuTheoThangNam(thang, nam);
        int soDonThanhCong = thongKeDao.demTongDonThanhCong(thang, nam);
        int soDonCho = thongKeDao.demSoDonTheoTrangThai("Chờ xác nhận", thang, nam);
        int soDonDaTra = thongKeDao.demSoDonTheoTrangThai("Đã trả phòng", thang, nam);
        int soDonDaHuy = thongKeDao.demSoDonTheoTrangThai("Đã hủy", thang, nam);

        binding.tvTongDoanhThuThongKe.setText("Tổng doanh thu: " + TienIch.dinhDangTien(tongDoanhThu));
        binding.tvSoDonThanhCongThongKe.setText("Số đơn đặt phòng thành công: " + soDonThanhCong + " đơn");
        binding.tvChiTietTrangThaiDonThongKe.setText("Chờ xác nhận: " + soDonCho
                + " • Đã trả phòng: " + soDonDaTra
                + " • Đã hủy: " + soDonDaHuy);

        List<ThongKeDao.TopPhongThongKe> topPhong = thongKeDao.layTopLoaiPhongDatNhieuNhat(thang, nam);
        adapter.capNhatDanhSach(topPhong);
    }
}

