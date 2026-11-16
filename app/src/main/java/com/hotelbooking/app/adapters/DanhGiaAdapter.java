package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemDanhGiaBinding;
import com.hotelbooking.app.models.DanhGia;

import java.util.List;

public class DanhGiaAdapter extends RecyclerView.Adapter<DanhGiaAdapter.DanhGiaViewHolder> {

    private List<DanhGia> danhSachDanhGia;

    public DanhGiaAdapter(List<DanhGia> danhSachDanhGia) {
        this.danhSachDanhGia = danhSachDanhGia;
    }

    public void capNhatDanhSach(List<DanhGia> danhSachMoi) {
        this.danhSachDanhGia = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DanhGiaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDanhGiaBinding binding = ItemDanhGiaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DanhGiaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DanhGiaViewHolder holder, int position) {
        DanhGia dg = danhSachDanhGia.get(position);
        String tenKhach = dg.getHoTenNguoiDung() != null ? dg.getHoTenNguoiDung() : ("Khách #" + dg.getMaND());
        holder.binding.tvTenKhachDanhGiaItem.setText(tenKhach);

        StringBuilder sao = new StringBuilder();
        for (int i = 0; i < dg.getSoSao(); i++) {
            sao.append("★");
        }
        sao.append(" (").append(dg.getSoSao()).append("/5)");
        holder.binding.tvSoSaoDanhGiaItem.setText(sao.toString());

        holder.binding.tvNoiDungDanhGiaItem.setText(dg.getNoiDung() != null && !dg.getNoiDung().isEmpty()
                ? dg.getNoiDung() : "Khách hàng hài lòng với dịch vụ.");
        holder.binding.tvNgayDanhGiaItem.setText("Ngày đánh giá: " + dg.getNgayDG());
    }

    @Override
    public int getItemCount() {
        return danhSachDanhGia != null ? danhSachDanhGia.size() : 0;
    }

    static class DanhGiaViewHolder extends RecyclerView.ViewHolder {
        final ItemDanhGiaBinding binding;

        public DanhGiaViewHolder(ItemDanhGiaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

