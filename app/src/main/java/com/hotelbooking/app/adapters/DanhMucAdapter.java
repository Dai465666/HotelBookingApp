package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemDanhMucBinding;
import com.hotelbooking.app.models.DanhMuc;

import java.util.List;

public class DanhMucAdapter extends RecyclerView.Adapter<DanhMucAdapter.DanhMucViewHolder> {

    public interface OnDanhMucActionListener {
        void onSuaDanhMuc(DanhMuc danhMuc);
        void onXoaDanhMuc(DanhMuc danhMuc);
    }

    private List<DanhMuc> danhSachDanhMuc;
    private final OnDanhMucActionListener listener;

    public DanhMucAdapter(List<DanhMuc> danhSachDanhMuc, OnDanhMucActionListener listener) {
        this.danhSachDanhMuc = danhSachDanhMuc;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<DanhMuc> danhSachMoi) {
        this.danhSachDanhMuc = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DanhMucViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDanhMucBinding binding = ItemDanhMucBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DanhMucViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DanhMucViewHolder holder, int position) {
        DanhMuc dm = danhSachDanhMuc.get(position);
        holder.binding.tvTenDMItem.setText("#" + dm.getMaDM() + " - " + dm.getTenDM());
        holder.binding.tvMoTaDMItem.setText(dm.getMoTa() != null ? dm.getMoTa() : "");

        holder.binding.btnSuaDMItem.setOnClickListener(v -> {
            if (listener != null) listener.onSuaDanhMuc(dm);
        });
        holder.binding.btnXoaDMItem.setOnClickListener(v -> {
            if (listener != null) listener.onXoaDanhMuc(dm);
        });
    }

    @Override
    public int getItemCount() {
        return danhSachDanhMuc != null ? danhSachDanhMuc.size() : 0;
    }

    static class DanhMucViewHolder extends RecyclerView.ViewHolder {
        final ItemDanhMucBinding binding;

        public DanhMucViewHolder(ItemDanhMucBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

