package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.databinding.ItemNguoiDungBinding;
import com.hotelbooking.app.models.NguoiDung;

import java.util.List;

public class NguoiDungAdapter extends RecyclerView.Adapter<NguoiDungAdapter.NguoiDungViewHolder> {

    public interface OnNguoiDungActionListener {
        void onXoaNguoiDung(NguoiDung nguoiDung);
    }

    private List<NguoiDung> danhSachNguoiDung;
    private final OnNguoiDungActionListener listener;

    public NguoiDungAdapter(List<NguoiDung> danhSachNguoiDung, OnNguoiDungActionListener listener) {
        this.danhSachNguoiDung = danhSachNguoiDung;
        this.listener = listener;
    }

    public void capNhatDanhSach(List<NguoiDung> danhSachMoi) {
        this.danhSachNguoiDung = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NguoiDungViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNguoiDungBinding binding = ItemNguoiDungBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NguoiDungViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NguoiDungViewHolder holder, int position) {
        NguoiDung nd = danhSachNguoiDung.get(position);
        holder.binding.tvHoTenNDItem.setText(nd.getHoTen() + " (@" + nd.getTenDangNhap() + ")");
        String sdt = nd.getSoDienThoai() != null ? nd.getSoDienThoai() : "Chưa có SĐT";
        String email = (nd.getEmail() != null && !nd.getEmail().isEmpty()) ? nd.getEmail() : "Chưa có Email";
        holder.binding.tvThongTinLienHeNDItem.setText("SĐT: " + sdt + " • Email: " + email);

        holder.binding.btnXoaNDItem.setOnClickListener(v -> {
            if (listener != null) listener.onXoaNguoiDung(nd);
        });
    }

    @Override
    public int getItemCount() {
        return danhSachNguoiDung != null ? danhSachNguoiDung.size() : 0;
    }

    static class NguoiDungViewHolder extends RecyclerView.ViewHolder {
        final ItemNguoiDungBinding binding;

        public NguoiDungViewHolder(ItemNguoiDungBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

