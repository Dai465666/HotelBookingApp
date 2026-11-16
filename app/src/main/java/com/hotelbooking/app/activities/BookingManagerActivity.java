package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.DonQuanLyAdapter;
import com.hotelbooking.app.database.DonDatPhongDao;
import com.hotelbooking.app.databinding.ActivityBookingManagerBinding;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class BookingManagerActivity extends AppCompatActivity {

    private ActivityBookingManagerBinding binding;
    private DonDatPhongDao donDatPhongDao;
    private SessionManager sessionManager;
    private DonQuanLyAdapter adapter;
    private String trangThaiLocHienTai = "Tất cả";

    private final ActivityResultLauncher<Intent> capNhatDonLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> taiDanhSachDonQuanLy()
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingManagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        donDatPhongDao = new DonDatPhongDao(this);
        sessionManager = new SessionManager(this);

        thietLapBoLocTrangThai();
        thietLapRecyclerView();
        taiDanhSachDonQuanLy();

        binding.btnQuayLaiTuBookingManager.setOnClickListener(v -> finish());
    }

    private void thietLapBoLocTrangThai() {
        String[] cacTrangThai = new String[]{
                "Tất cả",
                "Chờ xác nhận",
                "Đã xác nhận",
                "Đã nhận phòng",
                "Đã trả phòng",
                "Đã hủy"
        };
        ArrayAdapter<String> spnAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, cacTrangThai);
        spnAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnLocTrangThaiDon.setAdapter(spnAdapter);

        binding.spnLocTrangThaiDon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                trangThaiLocHienTai = cacTrangThai[position];
                taiDanhSachDonQuanLy();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void thietLapRecyclerView() {
        binding.rvQuanLyDonDatPhong.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonQuanLyAdapter(new ArrayList<>(), new DonQuanLyAdapter.OnDonQuanLyActionListener() {
            @Override
            public void onDuyetDon(DonDatPhong don) {
                // Duyệt đơn ('Đã xác nhận')
                if (donDatPhongDao.capNhatTrangThaiDon(don.getMaDon(), "Đã xác nhận")) {
                    Toast.makeText(BookingManagerActivity.this,
                            "Đã duyệt đơn #" + don.getMaDon(), Toast.LENGTH_SHORT).show();
                    taiDanhSachDonQuanLy();
                }
            }

            @Override
            public void onCheckIn(DonDatPhong don) {
                // Check-in ('Đã nhận phòng' -> tự chuyển trạng thái phòng sang 'Đang ở')
                if (donDatPhongDao.capNhatTrangThaiDon(don.getMaDon(), "Đã nhận phòng")) {
                    Toast.makeText(BookingManagerActivity.this,
                            "Check-in thành công! Phòng " + don.getSoPhong() + " đã chuyển sang 'Đang ở'.",
                            Toast.LENGTH_SHORT).show();
                    taiDanhSachDonQuanLy();
                }
            }

            @Override
            public void onCheckOut(DonDatPhong don) {
                // Check-out ('Đã trả phòng' -> tự chuyển phòng về 'Trống')
                if (donDatPhongDao.capNhatTrangThaiDon(don.getMaDon(), "Đã trả phòng")) {
                    Toast.makeText(BookingManagerActivity.this,
                            "Check-out thành công! Phòng " + don.getSoPhong() + " đã chuyển về 'Trống'.",
                            Toast.LENGTH_SHORT).show();
                    taiDanhSachDonQuanLy();
                }
            }

            @Override
            public void onHuyDon(DonDatPhong don) {
                new AlertDialog.Builder(BookingManagerActivity.this)
                        .setTitle("Xác nhận hủy đơn")
                        .setMessage("Bạn muốn hủy Đơn #" + don.getMaDon() + " của khách " + don.getTenKhachHang() + "?")
                        .setPositiveButton("Đồng ý hủy", (dialog, which) -> {
                            if (donDatPhongDao.huyDonDatPhong(don.getMaDon())) {
                                Toast.makeText(BookingManagerActivity.this,
                                        "Đã hủy đơn #" + don.getMaDon(), Toast.LENGTH_SHORT).show();
                                taiDanhSachDonQuanLy();
                            }
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
            }

            @Override
            public void onMoDichVu(DonDatPhong don) {
                Intent intent = new Intent(BookingManagerActivity.this, ServiceBookingActivity.class);
                Bundle bundle = new Bundle();
                bundle.putInt("MA_DON", don.getMaDon());
                bundle.putString("VAI_TRO", sessionManager.layVaiTro());
                intent.putExtras(bundle);
                capNhatDonLauncher.launch(intent);
            }

            @Override
            public void onThuTienThanhToan(DonDatPhong don) {
                // Mở PaymentActivity (Bundle: MA_DON) để thu tiền và xác nhận thanh toán
                Intent intent = new Intent(BookingManagerActivity.this, PaymentActivity.class);
                Bundle bundle = new Bundle();
                bundle.putInt("MA_DON", don.getMaDon());
                bundle.putDouble("TONG_TIEN", don.getTongTien());
                intent.putExtras(bundle);
                capNhatDonLauncher.launch(intent);
            }
        });
        binding.rvQuanLyDonDatPhong.setAdapter(adapter);
    }

    private void taiDanhSachDonQuanLy() {
        List<DonDatPhong> tatCaDon = donDatPhongDao.layTatCaDonDatPhong();
        List<DonDatPhong> ketQuaLoc = new ArrayList<>();
        for (DonDatPhong d : tatCaDon) {
            if ("Tất cả".equals(trangThaiLocHienTai) || trangThaiLocHienTai.equals(d.getTrangThai())) {
                ketQuaLoc.add(d);
            }
        }
        adapter.capNhatDanhSach(ketQuaLoc);
        binding.tvTrongQuanLyDon.setVisibility(ketQuaLoc.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

