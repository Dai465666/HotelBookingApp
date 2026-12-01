package com.hotelbooking.app.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.TopPhongAdapter;
import com.hotelbooking.app.database.DanhMucDao;
import com.hotelbooking.app.database.ThongKeDao;
import com.hotelbooking.app.databinding.ActivityStatisticsBinding;
import com.hotelbooking.app.models.DanhMuc;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private ActivityStatisticsBinding binding;
    private ThongKeDao thongKeDao;
    private DanhMucDao danhMucDao;
    private TopPhongAdapter adapter;

    private final List<Integer> dsGiaTriThang = new ArrayList<>();
    private final List<Integer> dsGiaTriNam = new ArrayList<>();
    private List<DanhMuc> danhSachDanhMuc = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatisticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        thongKeDao = new ThongKeDao(this);
        danhMucDao = new DanhMucDao(this);

        binding.rvTopPhongThongKe.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TopPhongAdapter(new ArrayList<>());
        binding.rvTopPhongThongKe.setAdapter(adapter);

        thietLapChonNgay();
        thietLapSpinnerLoaiPhong();
        thietLapBoLocThangNam();

        taiDuLieuThongKe();

        binding.btnLocThongKe.setOnClickListener(v -> taiDuLieuThongKe());
        binding.btnXoaLocThongKe.setOnClickListener(v -> datLaiBoLoc());
        binding.btnQuayLaiTuStatistics.setOnClickListener(v -> finish());
    }

    private void thietLapChonNgay() {
        binding.edtTuNgayThongKe.setOnClickListener(v -> hienThiDatePicker(binding.edtTuNgayThongKe));
        binding.edtDenNgayThongKe.setOnClickListener(v -> hienThiDatePicker(binding.edtDenNgayThongKe));
    }

    private void hienThiDatePicker(EditText edtTarget) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String ngayChon = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    edtTarget.setText(ngayChon);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void thietLapSpinnerLoaiPhong() {
        danhSachDanhMuc = new ArrayList<>();
        danhSachDanhMuc.add(new DanhMuc(0, "Tất cả loại phòng", ""));
        danhSachDanhMuc.addAll(danhMucDao.layTatCaDanhMuc());

        ArrayAdapter<DanhMuc> dmAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, danhSachDanhMuc);
        dmAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnLoaiPhongThongKe.setAdapter(dmAdapter);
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
        String tuNgay = binding.edtTuNgayThongKe.getText() != null
                ? binding.edtTuNgayThongKe.getText().toString().trim() : "";
        String denNgay = binding.edtDenNgayThongKe.getText() != null
                ? binding.edtDenNgayThongKe.getText().toString().trim() : "";

        // Kiểm tra hợp lệ nếu người dùng nhập cả 2 ngày
        if (!tuNgay.isEmpty() && !denNgay.isEmpty()) {
            if (!TienIch.kiemTraHopLeNgay(tuNgay, denNgay)) {
                Toast.makeText(this, "Từ ngày không được lớn hơn Đến ngày!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Lấy loại phòng được chọn
        DanhMuc dmChon = (DanhMuc) binding.spnLoaiPhongThongKe.getSelectedItem();
        int maDM = (dmChon != null) ? dmChon.getMaDM() : 0;

        // Lấy tháng và năm
        int thang = dsGiaTriThang.get(binding.spnThangThongKe.getSelectedItemPosition());
        int nam = dsGiaTriNam.get(binding.spnNamThongKe.getSelectedItemPosition());

        double tongDoanhThu = thongKeDao.tinhTongDoanhThuNangCao(tuNgay, denNgay, maDM, thang, nam);
        int soDonThanhCong = thongKeDao.demTongDonThanhCongNangCao(tuNgay, denNgay, maDM, thang, nam);
        int soDonCho = thongKeDao.demSoDonTheoTrangThaiNangCao("Chờ xác nhận", tuNgay, denNgay, maDM, thang, nam);
        int soDonDaTra = thongKeDao.demSoDonTheoTrangThaiNangCao("Đã trả phòng", tuNgay, denNgay, maDM, thang, nam);
        int soDonDaHuy = thongKeDao.demSoDonTheoTrangThaiNangCao("Đã hủy", tuNgay, denNgay, maDM, thang, nam);

        binding.tvTongDoanhThuThongKe.setText("Tổng doanh thu: " + TienIch.dinhDangTien(tongDoanhThu));
        binding.tvSoDonThanhCongThongKe.setText("Số đơn thành công: " + soDonThanhCong + " đơn");
        binding.tvChiTietTrangThaiDonThongKe.setText("Chờ xác nhận: " + soDonCho
                + " • Đã trả phòng: " + soDonDaTra
                + " • Đã hủy: " + soDonDaHuy);

        List<ThongKeDao.TopPhongThongKe> topPhong = thongKeDao.layTopLoaiPhongDatNhieuNhatNangCao(tuNgay, denNgay, maDM, thang, nam);
        adapter.capNhatDanhSach(topPhong);
    }

    private void datLaiBoLoc() {
        binding.edtTuNgayThongKe.setText("");
        binding.edtDenNgayThongKe.setText("");
        binding.spnLoaiPhongThongKe.setSelection(0);
        binding.spnThangThongKe.setSelection(0);
        binding.spnNamThongKe.setSelection(1); // Năm hiện tại
        taiDuLieuThongKe();
        Toast.makeText(this, "Đã đặt lại bộ lọc thống kê", Toast.LENGTH_SHORT).show();
    }
}
