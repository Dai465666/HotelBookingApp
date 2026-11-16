package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemDonQuanLyBinding;
import com.hotelbooking.app.models.DonDatPhong;
import com.hotelbooking.app.utils.TienIch;

import java.util.List;

public class DonQuanLyAdapter extends RecyclerView.Adapter<DonQuanLyAdapter.DonQuanLyViewHolder> {

    public interface OnDonQuanLyActionListener {
        void onDuyetDon(DonDatPhong don);
        void onCheckIn(DonDatPhong don);
        void onCheckOut(DonDatPhong don);
        void onHuyDon(DonDatPhong don);
        void onMoDichVu(DonDatPhong don);
        void onThuTienThanhToan(DonDatPhong don);
    }

    private List<DonDatPhong> danhSachDon;
    private final OnDonQuanLyActionListener listener;

    public DonQuanLyAdapter(List<DonDatPhong> danhSachDon, OnDonQuanLyActionListener listener) {
        this.danhSachDon = danhSachDon;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<DonDatPhong> danhSachMoi) {
        this.danhSachDon = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DonQuanLyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDonQuanLyBinding binding = ItemDonQuanLyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DonQuanLyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DonQuanLyViewHolder holder, int position) {
        DonDatPhong don = danhSachDon.get(position);
        String soPhong = don.getSoPhong() != null ? don.getSoPhong() : String.valueOf(don.getMaPhong());
        String tenDM = don.getTenDM() != null ? " (" + don.getTenDM() + ")" : "";
        holder.binding.tvTieuDeDonQL.setText("Đơn #" + don.getMaDon() + " • Phòng " + soPhong + tenDM);
        holder.binding.tvTrangThaiDonQL.setText(don.getTrangThai());

        String tenKH = don.getTenKhachHang() != null ? don.getTenKhachHang() : ("Mã KH #" + don.getMaND());
        String sdtKH = don.getSoDienThoaiKhach() != null ? don.getSoDienThoaiKhach() : "Chưa cập nhật";
        holder.binding.tvKhachHangDonQL.setText("Khách hàng: " + tenKH + " • SĐT: " + sdtKH);

        int soDem = TienIch.tinhSoDem(don.getNgayNhan(), don.getNgayTra());
        holder.binding.tvThoiGianDonQL.setText("Nhận: " + don.getNgayNhan() + " -> Trả: " + don.getNgayTra()
                + " (" + soDem + " đêm, " + don.getSoKhach() + " khách)");

        String trangThaiTT = don.getTrangThaiThanhToan() != null ? don.getTrangThaiThanhToan() : "Chưa thanh toán";
        holder.binding.tvTongTienDonQL.setText("Tổng tiền: "
                + TienIch.dinhDangTien(don.getTongTien()) + " • " + trangThaiTT);

        String trangThai = don.getTrangThai();
        boolean choXacNhan = "Chờ xác nhận".equals(trangThai);
        boolean daXacNhan = "Đã xác nhận".equals(trangThai);
        boolean daNhanPhong = "Đã nhận phòng".equals(trangThai);
        boolean daHuy = "Đã hủy".equals(trangThai);
        boolean daTraPhong = "Đã trả phòng".equals(trangThai);

        // Hiển thị nút theo đúng quy trình trạng thái đơn:
        // Chờ xác nhận -> Duyệt đơn ('Đã xác nhận')
        // Đã xác nhận -> Check-in ('Đã nhận phòng')
        // Đã nhận phòng -> Check-out ('Đã trả phòng')
        holder.binding.btnDuyetDonQL.setEnabled(choXacNhan);
        holder.binding.btnCheckInDonQL.setEnabled(daXacNhan);
        holder.binding.btnCheckOutDonQL.setEnabled(daNhanPhong);
        holder.binding.btnHuyDonQL.setEnabled(!daHuy && !daTraPhong);

        holder.binding.btnDichVuDonQL.setVisibility(!daHuy ? View.VISIBLE : View.GONE);
        holder.binding.btnThuTienDonQL.setVisibility(!daHuy ? View.VISIBLE : View.GONE);

        holder.binding.btnDuyetDonQL.setOnClickListener(v -> {
            if (listener != null) listener.onDuyetDon(don);
        });
        holder.binding.btnCheckInDonQL.setOnClickListener(v -> {
            if (listener != null) listener.onCheckIn(don);
        });
        holder.binding.btnCheckOutDonQL.setOnClickListener(v -> {
            if (listener != null) listener.onCheckOut(don);
        });
        holder.binding.btnHuyDonQL.setOnClickListener(v -> {
            if (listener != null) listener.onHuyDon(don);
        });
        holder.binding.btnDichVuDonQL.setOnClickListener(v -> {
            if (listener != null) listener.onMoDichVu(don);
        });
        holder.binding.btnThuTienDonQL.setOnClickListener(v -> {
            if (listener != null) listener.onThuTienThanhToan(don);
        });
    }

    @Override
    public int getItemCount() {
        return danhSachDon != null ? danhSachDon.size() : 0;
    }

    static class DonQuanLyViewHolder extends RecyclerView.ViewHolder {
        final ItemDonQuanLyBinding binding;

        public DonQuanLyViewHolder(ItemDonQuanLyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

