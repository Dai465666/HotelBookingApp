package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemPhongKhachBinding;
import com.hotelbooking.app.models.Phong;
import com.hotelbooking.app.utils.TienIch;

import java.util.List;

public class PhongKhachAdapter extends RecyclerView.Adapter<PhongKhachAdapter.PhongViewHolder> {

    public interface OnPhongClickListener {
        void onDatPhongClick(Phong phong);
        void onXemDanhGiaClick(Phong phong);
    }

    private List<Phong> danhSachPhong;
    private final OnPhongClickListener listener;

    public PhongKhachAdapter(List<Phong> danhSachPhong, OnPhongClickListener listener) {
        this.danhSachPhong = danhSachPhong;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<Phong> danhSachMoi) {
        this.danhSachPhong = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPhongKhachBinding binding = ItemPhongKhachBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PhongViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PhongViewHolder holder, int position) {
        Phong phong = danhSachPhong.get(position);
        String tenLoai = phong.getTenDM() != null ? phong.getTenDM() : "Phòng tiêu chuẩn";
        holder.binding.tvSoPhongItem.setText("Phòng " + phong.getSoPhong() + " - " + tenLoai);
        holder.binding.tvTrangThaiPhongItem.setText(phong.getTrangThai());
        holder.binding.tvChiTietPhongItem.setText("Tầng " + phong.getTang()
                + " • Sức chứa tối đa: " + phong.getSucChua() + " khách");
        holder.binding.tvMoTaPhongItem.setText(phong.getMoTa() != null ? phong.getMoTa() : "");
        holder.binding.tvGiaMoiDemItem.setText(TienIch.dinhDangTien(phong.getGiaMoiDem()) + " / đêm");

        boolean coTheDat = !"Bảo trì".equals(phong.getTrangThai());
        holder.binding.btnDatPhongNgayItem.setEnabled(coTheDat);

        holder.binding.btnDatPhongNgayItem.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDatPhongClick(phong);
            }
        });

        holder.binding.btnXemDanhGiaPhongItem.setOnClickListener(v -> {
            if (listener != null) {
                listener.onXemDanhGiaClick(phong);
            }
        });
    }

    @Override
    public int getItemCount() {
        return danhSachPhong != null ? danhSachPhong.size() : 0;
    }

    static class PhongViewHolder extends RecyclerView.ViewHolder {
        final ItemPhongKhachBinding binding;

        public PhongViewHolder(ItemPhongKhachBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

