package com.hotelbooking.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotelbooking.app.database.ThongKeDao;
import com.hotelbooking.app.databinding.ItemTopPhongBinding;
import com.hotelbooking.app.utils.TienIch;

import java.util.List;

public class TopPhongAdapter extends RecyclerView.Adapter<TopPhongAdapter.TopPhongViewHolder> {

    private List<ThongKeDao.TopPhongThongKe> danhSachTopPhong;

    public TopPhongAdapter(List<ThongKeDao.TopPhongThongKe> danhSachTopPhong) {
        this.danhSachTopPhong = danhSachTopPhong;
    }

    public void capNhatDanhSach(List<ThongKeDao.TopPhongThongKe> danhSachMoi) {
        this.danhSachTopPhong = danhSachMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TopPhongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTopPhongBinding binding = ItemTopPhongBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TopPhongViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TopPhongViewHolder holder, int position) {
        ThongKeDao.TopPhongThongKe item = danhSachTopPhong.get(position);
        holder.binding.tvHangTopPhong.setText("#" + (position + 1));
        String tenDM = item.getTenDM() != null ? item.getTenDM() : "Standard";
        holder.binding.tvTenTopPhong.setText("Phòng " + item.getSoPhong() + " - " + tenDM);
        holder.binding.tvDoanhThuTopPhong.setText("Doanh thu: " + TienIch.dinhDangTien(item.getTongDoanhThu()));
        holder.binding.tvSoLuotDatTopPhong.setText(item.getSoLuotDat() + " lượt đặt");
    }

    @Override
    public int getItemCount() {
        return danhSachTopPhong != null ? danhSachTopPhong.size() : 0;
    }

    static class TopPhongViewHolder extends RecyclerView.ViewHolder {
        final ItemTopPhongBinding binding;

        public TopPhongViewHolder(ItemTopPhongBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

