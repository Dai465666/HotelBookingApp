package com.hotelbooking.app.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hotelbooking.app.adapters.PhongKhachAdapter;
import com.hotelbooking.app.database.DonDatPhongDao;
import com.hotelbooking.app.database.PhongDao;
import com.hotelbooking.app.databinding.ActivityRoomListBinding;
import com.hotelbooking.app.databinding.DialogDatPhongBinding;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.models.Phong;
import com.hotelbooking.app.utils.SessionManager;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RoomListActivity extends AppCompatActivity {

    private ActivityRoomListBinding binding;
    private PhongDao phongDao;
    private DonDatPhongDao donDatPhongDao;
    private SessionManager sessionManager;
    private PhongKhachAdapter adapter;

    private String ngayNhanLoc = "";
    private String ngayTraLoc = "";
    private int maDMLoc = 0;
    private int soKhachLoc = 1;
    private int giaTuLoc = 0;
    private int giaDenLoc = 0;
    private boolean coBoLocTimKiem = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoomListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        phongDao = new PhongDao(this);
        donDatPhongDao = new DonDatPhongDao(this);
        sessionManager = new SessionManager(this);

        docBundleTimKiem();
        thietLapRecyclerView();
        taiDanhSachPhong();

        binding.btnDongDanhSachPhong.setOnClickListener(v -> finish());
    }

    private void docBundleTimKiem() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null && bundle.containsKey("NGAY_NHAN")) {
            coBoLocTimKiem = true;
            ngayNhanLoc = bundle.getString("NGAY_NHAN", TienIch.layNgayHienTai());
            ngayTraLoc = bundle.getString("NGAY_TRA", TienIch.layNgayMai());
            maDMLoc = bundle.getInt("MA_DM", 0);
            soKhachLoc = bundle.getInt("SO_KHACH", 1);
            giaTuLoc = bundle.getInt("GIA_TU", 0);
            giaDenLoc = bundle.getInt("GIA_DEN", 10000000);

            binding.tvThongTinBoLocPhong.setText("Nhận: " + ngayNhanLoc + " -> Trả: " + ngayTraLoc
                    + " • Tối thiểu " + soKhachLoc + " khách");
        } else {
            ngayNhanLoc = TienIch.layNgayHienTai();
            ngayTraLoc = TienIch.layNgayMai();
            binding.tvThongTinBoLocPhong.setText("Danh sách toàn bộ phòng khách sạn");
        }
    }

    private void thietLapRecyclerView() {
        binding.rvDanhSachPhong.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PhongKhachAdapter(new ArrayList<>(), new PhongKhachAdapter.OnPhongClickListener() {
            @Override
            public void onDatPhongClick(Phong phong) {
                hienThiHopThoaiDatPhong(phong);
            }

            @Override
            public void onXemDanhGiaClick(Phong phong) {
                Intent intent = new Intent(RoomListActivity.this, ReviewRoomActivity.class);
                Bundle b = new Bundle();
                b.putInt("MA_PHONG", phong.getMaPhong());
                b.putInt("MA_DON", 0); // Chế độ chỉ xem đánh giá của phòng
                b.putInt("MA_ND", sessionManager.layMaND());
                intent.putExtras(b);
                startActivity(intent);
            }
        });
        binding.rvDanhSachPhong.setAdapter(adapter);
    }

    private void taiDanhSachPhong() {
        List<Phong> danhSach;
        if (coBoLocTimKiem) {
            danhSach = phongDao.timKiemPhong(ngayNhanLoc, ngayTraLoc, maDMLoc, soKhachLoc, giaTuLoc, giaDenLoc);
        } else {
            danhSach = phongDao.layTatCaPhong();
        }
        adapter.capNhatDanhSach(danhSach);
        binding.tvTrongDanhSachPhong.setVisibility(danhSach.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void hienThiHopThoaiDatPhong(Phong phong) {
        DialogDatPhongBinding dialogBinding = DialogDatPhongBinding.inflate(getLayoutInflater());
        dialogBinding.tvThongTinPhongDialog.setText("Đặt Phòng " + phong.getSoPhong()
                + " (" + (phong.getTenDM() != null ? phong.getTenDM() : "") + ")");
        dialogBinding.edtNgayNhanDialog.setText(ngayNhanLoc);
        dialogBinding.edtNgayTraDialog.setText(ngayTraLoc);
        dialogBinding.edtSoKhachDialog.setText(String.valueOf(Math.min(soKhachLoc, phong.getSucChua())));

        capNhatTamTinhDialog(dialogBinding, phong);

        dialogBinding.edtNgayNhanDialog.setOnClickListener(v ->
                chonNgayDialog(dialogBinding.edtNgayNhanDialog, dialogBinding, phong));
        dialogBinding.edtNgayTraDialog.setOnClickListener(v ->
                chonNgayDialog(dialogBinding.edtNgayTraDialog, dialogBinding, phong));

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận đặt phòng")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("XÁC NHẬN ĐẶT", (dialog, which) -> {
                    thucHienTaoDonDatPhong(phong, dialogBinding);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void chonNgayDialog(EditText targetEdt, DialogDatPhongBinding dialogBinding, Phong phong) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String ngay = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            targetEdt.setText(ngay);
            capNhatTamTinhDialog(dialogBinding, phong);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void capNhatTamTinhDialog(DialogDatPhongBinding dialogBinding, Phong phong) {
        String nn = dialogBinding.edtNgayNhanDialog.getText() != null
                ? dialogBinding.edtNgayNhanDialog.getText().toString().trim() : "";
        String nt = dialogBinding.edtNgayTraDialog.getText() != null
                ? dialogBinding.edtNgayTraDialog.getText().toString().trim() : "";
        int soDem = TienIch.tinhSoDem(nn, nt);
        double tamTinh = soDem * phong.getGiaMoiDem();
        dialogBinding.tvTamTinhDialog.setText("Số đêm: " + soDem + " đêm • Tổng tiền phòng: " + TienIch.dinhDangTien(tamTinh));
    }

    private void thucHienTaoDonDatPhong(Phong phong, DialogDatPhongBinding dialogBinding) {
        String ngayNhan = dialogBinding.edtNgayNhanDialog.getText() != null
                ? dialogBinding.edtNgayNhanDialog.getText().toString().trim() : "";
        String ngayTra = dialogBinding.edtNgayTraDialog.getText() != null
                ? dialogBinding.edtNgayTraDialog.getText().toString().trim() : "";
        String soKhachStr = dialogBinding.edtSoKhachDialog.getText() != null
                ? dialogBinding.edtSoKhachDialog.getText().toString().trim() : "1";

        if (!TienIch.kiemTraHopLeNgay(ngayNhan, ngayTra)) {
            Toast.makeText(this, "Ngày nhận/trả không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        int soKhach;
        try {
            soKhach = Integer.parseInt(soKhachStr);
        } catch (NumberFormatException e) {
            soKhach = 1;
        }

        if (soKhach <= 0 || soKhach > phong.getSucChua()) {
            Toast.makeText(this, "Số khách vượt quá sức chứa tối đa của phòng (" + phong.getSucChua() + " khách)!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!phongDao.kiemTraPhongTrong(phong.getMaPhong(), ngayNhan, ngayTra)) {
            Toast.makeText(this, "Phòng đã có lịch đặt trùng trong khoảng thời gian này!", Toast.LENGTH_LONG).show();
            return;
        }

        int maND = sessionManager.layMaND();
        double tongTien = donDatPhongDao.tinhTongTien(phong.getMaPhong(), ngayNhan, ngayTra, 0);

        DonDatPhong donMoi = new DonDatPhong(
                maND,
                phong.getMaPhong(),
                ngayNhan,
                ngayTra,
                soKhach,
                tongTien,
                "Chờ xác nhận",
                TienIch.layNgayHienTai()
        );

        long maDonMoi = donDatPhongDao.taoDonDatPhong(donMoi);
        if (maDonMoi > 0) {
            Toast.makeText(this, "Đặt phòng thành công! Mã đơn #" + maDonMoi, Toast.LENGTH_SHORT).show();
            // RoomListActivity -> MyBookingsActivity: Bundle: MA_DON sau khi đặt phòng thành công
            Intent intent = new Intent(RoomListActivity.this, MyBookingsActivity.class);
            Bundle bundle = new Bundle();
            bundle.putInt("MA_DON", (int) maDonMoi);
            intent.putExtras(bundle);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Không thể đặt phòng, vui lòng kiểm tra lại!", Toast.LENGTH_SHORT).show();
        }
    }
}

