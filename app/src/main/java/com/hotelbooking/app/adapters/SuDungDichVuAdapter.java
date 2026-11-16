package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemSuDungDichVuBinding;
import com.hotelbooking.app.models.SuDungDichVu;
import com.hotelbooking.app.utils.TienIch;

import java.util.List;

public class SuDungDichVuAdapter extends RecyclerView.Adapter<SuDungDichVuAdapter.SuDungDichVuViewHolder> {

    public interface OnXoaSuDungDichVuListener {
        void onXoaSuDungDichVu(SuDungDichVu suDungDichVu);
    }

    private List<SuDungDichVu> danhSachSuDung;
    private final OnXoaSuDungDichVuListener listener;

    public SuDungDichVuAdapter(List<SuDungDichVu> danhSachSuDung, OnXoaSuDungDichVuListener listener) {
        this.danhSachSuDung = danhSachSuDung;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<SuDungDichVu> danhSachMoi) {
        this.danhSachSuDung = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SuDungDichVuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSuDungDichVuBinding binding = ItemSuDungDichVuBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SuDungDichVuViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SuDungDichVuViewHolder holder, int position) {
        SuDungDichVu sd = danhSachSuDung.get(position);
        String tenDV = sd.getTenDV() != null ? sd.getTenDV() : ("Dịch vụ #" + sd.getMaDV());
        String dvt = sd.getDonViTinh() != null ? sd.getDonViTinh() : "Lần";

        holder.binding.tvTenDichVuSDItem.setText(tenDV);
        holder.binding.tvChiTietDichVuSDItem.setText("Số lượng: " + sd.getSoLuong() + " " + dvt
                + " • Ngày: " + sd.getNgaySuDung());
        holder.binding.tvThanhTienDichVuSDItem.setText("Thành tiền: " + TienIch.dinhDangTien(sd.getThanhTien()));

        holder.binding.btnXoaDichVuSDItem.setOnClickListener(v -> {
            if (listener != null) listener.onXoaSuDungDichVu(sd);
        });
    }

    @Override
    public int getItemCount() {
        return danhSachSuDung != null ? danhSachSuDung.size() : 0;
    }

    static class SuDungDichVuViewHolder extends RecyclerView.ViewHolder {
        final ItemSuDungDichVuBinding binding;

        public SuDungDichVuViewHolder(ItemSuDungDichVuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

