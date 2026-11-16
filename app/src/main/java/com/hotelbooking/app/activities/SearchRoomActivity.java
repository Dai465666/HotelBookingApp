package com.hotelbooking.app.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotelbooking.app.database.DanhMucDao;
import com.hotelbooking.app.databinding.ActivitySearchRoomBinding;
import com.hotelbooking.app.models.DanhMuc;
import com.hotelbooking.app.utils.TienIch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SearchRoomActivity extends AppCompatActivity {

    private ActivitySearchRoomBinding binding;
    private DanhMucDao danhMucDao;
    private List<DanhMuc> danhSachDanhMuc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchRoomBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        danhMucDao = new DanhMucDao(this);

        khoiTaoDuLieuMacDinh();
        thietLapSuKien();
    }

    private void khoiTaoDuLieuMacDinh() {
        binding.edtNgayNhanTimKiem.setText(TienIch.layNgayHienTai());
        binding.edtNgayTraTimKiem.setText(TienIch.layNgayMai());

        danhSachDanhMuc = new ArrayList<>();
        danhSachDanhMuc.add(new DanhMuc(0, "Tất cả loại phòng", ""));
        danhSachDanhMuc.addAll(danhMucDao.layTatCaDanhMuc());

        ArrayAdapter<DanhMuc> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachDanhMuc
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spnDanhMucTimKiem.setAdapter(adapter);
    }

    private void thietLapSuKien() {
        binding.edtNgayNhanTimKiem.setOnClickListener(v -> hienThiChonNgay(binding.edtNgayNhanTimKiem));
        binding.edtNgayTraTimKiem.setOnClickListener(v -> hienThiChonNgay(binding.edtNgayTraTimKiem));

        binding.btnThucHienTimKiem.setOnClickListener(v -> chuyenSangDanhSachPhong());
        binding.btnQuayLaiHomeTuSearch.setOnClickListener(v -> finish());
    }

    private void hienThiChonNgay(EditText editText) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String ngayChon = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    editText.setText(ngayChon);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void chuyenSangDanhSachPhong() {
        String ngayNhan = binding.edtNgayNhanTimKiem.getText() != null
                ? binding.edtNgayNhanTimKiem.getText().toString().trim() : "";
        String ngayTra = binding.edtNgayTraTimKiem.getText() != null
                ? binding.edtNgayTraTimKiem.getText().toString().trim() : "";

        if (!TienIch.kiemTraHopLeNgay(ngayNhan, ngayTra)) {
            Toast.makeText(this, "Ngày trả phòng phải lớn hơn hoặc bằng ngày nhận phòng!", Toast.LENGTH_SHORT).show();
            return;
        }

        DanhMuc dmChon = (DanhMuc) binding.spnDanhMucTimKiem.getSelectedItem();
        int maDM = dmChon != null ? dmChon.getMaDM() : 0;

        int soKhach = docSoNguyen(binding.edtSoKhachTimKiem, 1);
        int giaTu = docSoNguyen(binding.edtGiaTuTimKiem, 0);
        int giaDen = docSoNguyen(binding.edtGiaDenTimKiem, 10000000);

        if (giaTu > giaDen) {
            Toast.makeText(this, "Giá khởi điểm không được lớn hơn giá tối đa!", Toast.LENGTH_SHORT).show();
            return;
        }

        // SearchRoomActivity -> RoomListActivity: Bundle: NGAY_NHAN, NGAY_TRA, MA_DM, SO_KHACH, GIA_TU, GIA_DEN
        Intent intent = new Intent(SearchRoomActivity.this, RoomListActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("NGAY_NHAN", ngayNhan);
        bundle.putString("NGAY_TRA", ngayTra);
        bundle.putInt("MA_DM", maDM);
        bundle.putInt("SO_KHACH", soKhach);
        bundle.putInt("GIA_TU", giaTu);
        bundle.putInt("GIA_DEN", giaDen);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    private int docSoNguyen(EditText edt, int macDinh) {
        try {
            String s = edt.getText() != null ? edt.getText().toString().trim() : "";
            return s.isEmpty() ? macDinh : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }
}

