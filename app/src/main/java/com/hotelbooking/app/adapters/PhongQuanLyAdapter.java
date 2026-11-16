package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemPhongQuanLyBinding;
import com.hotelbooking.app.models.Phong;
import com.hotelbooking.app.utils.TienIch;

import java.util.List;

public class PhongQuanLyAdapter extends RecyclerView.Adapter<PhongQuanLyAdapter.PhongQLViewHolder> {

    public interface OnPhongQLActionListener {
        void onSuaPhong(Phong phong);
        void onXoaPhong(Phong phong);
    }

    private List<Phong> danhSachPhong;
    private final OnPhongQLActionListener listener;

    public PhongQuanLyAdapter(List<Phong> danhSachPhong, OnPhongQLActionListener listener) {
        this.danhSachPhong = danhSachPhong;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<Phong> danhSachMoi) {
        this.danhSachPhong = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhongQLViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPhongQuanLyBinding binding = ItemPhongQuanLyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PhongQLViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PhongQLViewHolder holder, int position) {
        Phong p = danhSachPhong.get(position);
        String tenDM = p.getTenDM() != null ? p.getTenDM() : ("Mã DM #" + p.getMaDM());
        holder.binding.tvTenPhongQLItem.setText("Phòng " + p.getSoPhong() + " - " + tenDM);
        holder.binding.tvTrangThaiPhongQLItem.setText(p.getTrangThai());
        holder.binding.tvThongSoPhongQLItem.setText("Tầng " + p.getTang()
                + " • Sức chứa: " + p.getSucChua() + " khách • Giá: " + TienIch.dinhDangTien(p.getGiaMoiDem()) + "/đêm");
        holder.binding.tvMoTaPhongQLItem.setText(p.getMoTa() != null ? p.getMoTa() : "");

        holder.binding.btnSuaPhongQLItem.setOnClickListener(v -> {
            if (listener != null) listener.onSuaPhong(p);
        });
        holder.binding.btnXoaPhongQLItem.setOnClickListener(v -> {
            if (listener != null) listener.onXoaPhong(p);
        });
    }

    @Override
    public int getItemCount() {
        return danhSachPhong != null ? danhSachPhong.size() : 0;
    }

    static class PhongQLViewHolder extends RecyclerView.ViewHolder {
        final ItemPhongQuanLyBinding binding;

        public PhongQLViewHolder(ItemPhongQuanLyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

