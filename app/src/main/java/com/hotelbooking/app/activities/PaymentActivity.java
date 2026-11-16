package com.hotelbooking.app.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotelbooking.app.database.DonDatPhongDao;
import com.hotelbooking.app.database.SuDungDichVuDao;
import com.hotelbooking.app.database.ThanhToanDao;
import com.hotelbooking.app.databinding.ActivityPaymentBinding;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.models.ThanhToan;
import com.hotelbooking.app.utils.TienIch;

public class PaymentActivity extends AppCompatActivity {

    private ActivityPaymentBinding binding;
    private DonDatPhongDao donDatPhongDao;
    private SuDungDichVuDao suDungDichVuDao;
    private ThanhToanDao thanhToanDao;

    private int maDon;
    private double tongTienThanhToan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        donDatPhongDao = new DonDatPhongDao(this);
        suDungDichVuDao = new SuDungDichVuDao(this);
        thanhToanDao = new ThanhToanDao(this);

        // Nhận Bundle: MA_DON, TONG_TIEN
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            maDon = bundle.getInt("MA_DON", 0);
            tongTienThanhToan = bundle.getDouble("TONG_TIEN", 0);
        }

        hienThiChiTietHoaDon();

        binding.btnXacNhanThanhToan.setOnClickListener(v -> xuLyThanhToan());
        binding.btnDongThanhToan.setOnClickListener(v -> finish());
    }

    private void hienThiChiTietHoaDon() {
        // Cập nhật lại tổng tiền chuẩn xác từ CSDL: (soDem * GiaMoiDem) + tongTienDichVu
        tongTienThanhToan = donDatPhongDao.capNhatTongTien(maDon);
        DonDatPhong don = donDatPhongDao.layDonTheoMa(maDon);
        if (don == null) {
            Toast.makeText(this, "Không tìm thấy thông tin đơn #" + maDon, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int soDem = TienIch.tinhSoDem(don.getNgayNhan(), don.getNgayTra());
        double tienPhong = soDem * don.getGiaMoiDem();
        double tienDichVu = suDungDichVuDao.tinhTongTienDichVuTheoDon(maDon);

        binding.tvMaDonThanhToan.setText("Đơn đặt phòng #" + don.getMaDon()
                + " • Khách hàng: " + (don.getTenKhachHang() != null ? don.getTenKhachHang() : ""));
        binding.tvChiTietPhongThanhToan.setText("Phòng " + don.getSoPhong()
                + " (" + (don.getTenDM() != null ? don.getTenDM() : "") + ") • "
                + don.getNgayNhan() + " -> " + don.getNgayTra() + " (" + soDem + " đêm)");
        binding.tvTienPhongThanhToan.setText("Tiền phòng (" + soDem + " đêm x "
                + TienIch.dinhDangTien(don.getGiaMoiDem()) + "): " + TienIch.dinhDangTien(tienPhong));
        binding.tvTienDichVuThanhToan.setText("Tiền dịch vụ đi kèm: " + TienIch.dinhDangTien(tienDichVu));
        binding.tvTongCongThanhToan.setText("TỔNG THANH TOÁN: " + TienIch.dinhDangTien(tongTienThanhToan));

        ThanhToan ttHienTai = thanhToanDao.layThongTinThanhToan(maDon);
        if (ttHienTai != null && "Đã thanh toán".equals(ttHienTai.getTrangThai())) {
            binding.tvTrangThaiThanhToanHienTai.setText("Trạng thái: Đã thanh toán ("
                    + ttHienTai.getPhuongThuc() + " - " + ttHienTai.getNgayThanhToan() + ")");
            binding.btnXacNhanThanhToan.setText("CẬP NHẬT PHƯƠNG THỨC THANH TOÁN");
        } else {
            binding.tvTrangThaiThanhToanHienTai.setText("Trạng thái: Chưa thanh toán");
        }
    }

    private void xuLyThanhToan() {
        String phuongThuc;
        int checkedId = binding.rgPhuongThucThanhToan.getCheckedRadioButtonId();
        if (checkedId == binding.rbChuyenKhoan.getId()) {
            phuongThuc = "Chuyển khoản";
        } else if (checkedId == binding.rbThe.getId()) {
            phuongThuc = "Thẻ";
        } else {
            phuongThuc = "Tiền mặt";
        }

        ThanhToan thanhToan = new ThanhToan(
                maDon,
                tongTienThanhToan,
                phuongThuc,
                TienIch.layNgayHienTai(),
                "Đã thanh toán"
        );

        long ketQua = thanhToanDao.ghiNhanThanhToan(thanhToan);
        if (ketQua > 0) {
            Toast.makeText(this, "Đã ghi nhận thanh toán thành công!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Lỗi khi lưu thanh toán!", Toast.LENGTH_SHORT).show();
        }
    }
}

