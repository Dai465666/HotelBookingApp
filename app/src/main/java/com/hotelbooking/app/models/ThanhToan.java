package com.hotelbooking.app.models;

import java.io.Serializable;

public class ThanhToan implements Serializable {
    private int maTT;
    private int maDon;
    private double soTien;
    private String phuongThuc; // 'Tiền mặt', 'Chuyển khoản', 'Thẻ'
    private String ngayThanhToan;
    private String trangThai; // 'Chưa thanh toán', 'Đã thanh toán'

    public ThanhToan() {
    }

    public ThanhToan(int maTT, int maDon, double soTien, String phuongThuc, String ngayThanhToan, String trangThai) {
        this.maTT = maTT;
        this.maDon = maDon;
        this.soTien = soTien;
        this.phuongThuc = phuongThuc;
        this.ngayThanhToan = ngayThanhToan;
        this.trangThai = trangThai;
    }

    public ThanhToan(int maDon, double soTien, String phuongThuc, String ngayThanhToan, String trangThai) {
        this.maDon = maDon;
        this.soTien = soTien;
        this.phuongThuc = phuongThuc;
        this.ngayThanhToan = ngayThanhToan;
        this.trangThai = trangThai;
    }

    public int getMaTT() {
        return maTT;
    }

    public void setMaTT(int maTT) {
        this.maTT = maTT;
    }

    public int getMaDon() {
        return maDon;
    }

    public void setMaDon(int maDon) {
        this.maDon = maDon;
    }

    public double getSoTien() {
        return soTien;
    }

    public void setSoTien(double soTien) {
        this.soTien = soTien;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(String ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}

