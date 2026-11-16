package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.database.DanhGiaDao;
import com.hotelbooking.app.databinding.ItemDonDatPhongKhachBinding;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.utils.TienIch;

import java.util.List;

public class DonDatPhongKhachAdapter extends RecyclerView.Adapter<DonDatPhongKhachAdapter.DonKhachViewHolder> {

    public interface OnDonKhachActionListener {
        void onMoDichVu(DonDatPhong don);
        void onMoThanhToan(DonDatPhong don);
        void onMoDanhGia(DonDatPhong don);
        void onHuyDon(DonDatPhong don);
    }

    private List<DonDatPhong> danhSachDon;
    private final DanhGiaDao danhGiaDao;
    private final OnDonKhachActionListener listener;

    public DonDatPhongKhachAdapter(List<DonDatPhong> danhSachDon,
                                   DanhGiaDao danhGiaDao,
                                   OnDonKhachActionListener listener) {
        this.danhSachDon = danhSachDon;
        this.danhGiaDao = danhGiaDao;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<DonDatPhong> danhSachMoi) {
        this.danhSachDon = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DonKhachViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDonDatPhongKhachBinding binding = ItemDonDatPhongKhachBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DonKhachViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DonKhachViewHolder holder, int position) {
        DonDatPhong don = danhSachDon.get(position);
        String soPhong = don.getSoPhong() != null ? don.getSoPhong() : String.valueOf(don.getMaPhong());
        String tenDM = don.getTenDM() != null ? " (" + don.getTenDM() + ")" : "";
        holder.binding.tvMaDonVaPhongKhach.setText("Đơn #" + don.getMaDon() + " • Phòng " + soPhong + tenDM);
        holder.binding.tvTrangThaiDonKhach.setText(don.getTrangThai());

        int soDem = TienIch.tinhSoDem(don.getNgayNhan(), don.getNgayTra());
        holder.binding.tvThoiGianLuuTruKhach.setText("Nhận: " + don.getNgayNhan()
                + " • Trả: " + don.getNgayTra() + " (" + soDem + " đêm, " + don.getSoKhach() + " khách)");

        String trangThaiTT = don.getTrangThaiThanhToan() != null ? don.getTrangThaiThanhToan() : "Chưa thanh toán";
        holder.binding.tvTongTienVaTTKhach.setText("Tổng tiền: "
                + TienIch.dinhDangTien(don.getTongTien()) + " • " + trangThaiTT);

        String trangThaiDon = don.getTrangThai();
        boolean daHuy = "Đã hủy".equals(trangThaiDon);
        boolean daTraPhong = "Đã trả phòng".equals(trangThaiDon);
        boolean daThanhToan = "Đã thanh toán".equals(trangThaiTT) || "Đã thanh toán".equals(trangThaiDon);

        // 1. Nút Hủy phòng: chỉ hiển thị nếu trạng thái 'Chờ xác nhận'
        holder.binding.btnHuyDonKhach.setVisibility("Chờ xác nhận".equals(trangThaiDon) ? View.VISIBLE : View.GONE);

        // 2. Nút Dịch vụ: hiển thị khi đơn chưa hủy
        holder.binding.btnDichVuDonKhach.setVisibility(!daHuy ? View.VISIBLE : View.GONE);

        // 3. Nút Thanh toán: hiển thị khi đơn chưa hủy và chưa thanh toán
        holder.binding.btnThanhToanDonKhach.setVisibility((!daHuy && !daThanhToan) ? View.VISIBLE : View.GONE);

        // 4. Nút Đánh giá: hiển thị nếu trạng thái 'Đã trả phòng' và chưa đánh giá
        boolean daDanhGia = danhGiaDao.kiemTraDonDaDanhGia(don.getMaDon());
        holder.binding.btnDanhGiaDonKhach.setVisibility((daTraPhong && !daDanhGia) ? View.VISIBLE : View.GONE);

        holder.binding.btnDichVuDonKhach.setOnClickListener(v -> {
            if (listener != null) listener.onMoDichVu(don);
        });
        holder.binding.btnThanhToanDonKhach.setOnClickListener(v -> {
            if (listener != null) listener.onMoThanhToan(don);
        });
        holder.binding.btnDanhGiaDonKhach.setOnClickListener(v -> {
            if (listener != null) listener.onMoDanhGia(don);
        });
        holder.binding.btnHuyDonKhach.setOnClickListener(v -> {
            if (listener != null) listener.onHuyDon(don);
        });
    }

    @Override
    public int getItemCount() {
        return danhSachDon != null ? danhSachDon.size() : 0;
    }

    static class DonKhachViewHolder extends RecyclerView.ViewHolder {
        final ItemDonDatPhongKhachBinding binding;

        public DonKhachViewHolder(ItemDonDatPhongKhachBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

