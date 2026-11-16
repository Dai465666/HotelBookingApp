package com.hotelbooking.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.DonDatPhongKhachAdapter;
import com.hotelbooking.app.database.DanhGiaDao;
import com.hotelbooking.app.database.DonDatPhongDao;
import com.hotelbooking.app.databinding.ActivityMyBookingsBinding;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.utils.SessionManager;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private ActivityMyBookingsBinding binding;
    private DonDatPhongDao donDatPhongDao;
    private DanhGiaDao danhGiaDao;
    private SessionManager sessionManager;
    private DonDatPhongKhachAdapter adapter;

    // Nhận lại TONG_TIEN_DV từ ServiceBookingActivity qua setResult()
    private final ActivityResultLauncher<Intent> dichVuLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    double tongTienDV = result.getData().getDoubleExtra("TONG_TIEN_DV", 0);
                    int maDon = result.getData().getIntExtra("MA_DON", 0);
                    if (maDon > 0) {
                        donDatPhongDao.capNhatTongTien(maDon);
                    }
                    Toast.makeText(this,
                            "Đã cập nhật dịch vụ (Tổng tiền DV: " + TienIch.dinhDangTien(tongTienDV) + ")",
                            Toast.LENGTH_SHORT).show();
                }
                taiDanhSachDonCuaToi();
            }
    );

    // Nhận RESULT_OK từ PaymentActivity khi thanh toán xong
    private final ActivityResultLauncher<Intent> thanhToanLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Toast.makeText(this, "Thanh toán đơn đặt phòng thành công!", Toast.LENGTH_SHORT).show();
                }
                taiDanhSachDonCuaToi();
            }
    );

    // Nhận kết quả đánh giá từ ReviewRoomActivity
    private final ActivityResultLauncher<Intent> danhGiaLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> taiDanhSachDonCuaToi()
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyBookingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        donDatPhongDao = new DonDatPhongDao(this);
        danhGiaDao = new DanhGiaDao(this);
        sessionManager = new SessionManager(this);

        // Kiểm tra Bundle MA_DON nếu chuyển từ RoomListActivity sau khi đặt phòng thành công
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("MA_DON")) {
            int maDonMoi = extras.getInt("MA_DON", 0);
            if (maDonMoi > 0) {
                Toast.makeText(this, "Đơn đặt phòng mới #" + maDonMoi + " đã được ghi nhận!", Toast.LENGTH_SHORT).show();
            }
        }

        thietLapRecyclerView();
        taiDanhSachDonCuaToi();

        binding.btnQuayLaiTuMyBookings.setOnClickListener(v -> finish());
    }

    private void thietLapRecyclerView() {
        binding.rvDonDatPhongCuaToi.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonDatPhongKhachAdapter(new ArrayList<>(), danhGiaDao,
                new DonDatPhongKhachAdapter.OnDonKhachActionListener() {
                    @Override
                    public void onMoDichVu(DonDatPhong don) {
                        // Mở ServiceBookingActivity (Bundle: MA_DON, VAI_TRO)
                        Intent intent = new Intent(MyBookingsActivity.this, ServiceBookingActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putInt("MA_DON", don.getMaDon());
                        bundle.putString("VAI_TRO", sessionManager.layVaiTro());
                        intent.putExtras(bundle);
                        dichVuLauncher.launch(intent);
                    }

                    @Override
                    public void onMoThanhToan(DonDatPhong don) {
                        // Mở PaymentActivity (Bundle: MA_DON, TONG_TIEN)
                        Intent intent = new Intent(MyBookingsActivity.this, PaymentActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putInt("MA_DON", don.getMaDon());
                        bundle.putDouble("TONG_TIEN", don.getTongTien());
                        intent.putExtras(bundle);
                        thanhToanLauncher.launch(intent);
                    }

                    @Override
                    public void onMoDanhGia(DonDatPhong don) {
                        // Mở ReviewRoomActivity (Bundle: MA_PHONG, MA_DON, MA_ND)
                        Intent intent = new Intent(MyBookingsActivity.this, ReviewRoomActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putInt("MA_PHONG", don.getMaPhong());
                        bundle.putInt("MA_DON", don.getMaDon());
                        bundle.putInt("MA_ND", don.getMaND());
                        intent.putExtras(bundle);
                        danhGiaLauncher.launch(intent);
                    }

                    @Override
                    public void onHuyDon(DonDatPhong don) {
                        xacNhanHuyDonDatPhong(don);
                    }
                });
        binding.rvDonDatPhongCuaToi.setAdapter(adapter);
    }

    private void taiDanhSachDonCuaToi() {
        int maND = sessionManager.layMaND();
        List<DonDatPhong> danhSach = donDatPhongDao.layDanhSachDonTheoNguoiDung(maND);
        adapter.capNhatDanhSach(danhSach);
        binding.tvTrongDonCuaToi.setVisibility(danhSach.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void xacNhanHuyDonDatPhong(DonDatPhong don) {
        if (!"Chờ xác nhận".equals(don.getTrangThai())) {
            Toast.makeText(this, "Chỉ có thể hủy đơn khi đang ở trạng thái 'Chờ xác nhận'!", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Hủy đơn đặt phòng")
                .setMessage("Bạn có chắc chắn muốn hủy Đơn #" + don.getMaDon() + " (Phòng " + don.getSoPhong() + ") không?")
                .setPositiveButton("Đồng ý hủy", (dialog, which) -> {
                    if (donDatPhongDao.huyDonDatPhong(don.getMaDon())) {
                        Toast.makeText(this, "Đã hủy đơn #" + don.getMaDon(), Toast.LENGTH_SHORT).show();
                        taiDanhSachDonCuaToi();
                    } else {
                        Toast.makeText(this, "Không thể hủy đơn!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }
}

