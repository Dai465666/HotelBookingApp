package com.hotelbooking.app.models;

import java.io.Serializable;

public class DanhGia implements Serializable {
    private int maDG;
    private int maDon;
    private int maND;
    private int maPhong;
    private int soSao; // 1-5
    private String noiDung;
    private String ngayDG;

    // Trường hỗ trợ hiển thị
    private String hoTenNguoiDung;
    private String soPhong;

    public DanhGia() {
    }

    public DanhGia(int maDG, int maDon, int maND, int maPhong, int soSao, String noiDung, String ngayDG) {
        this.maDG = maDG;
        this.maDon = maDon;
        this.maND = maND;
        this.maPhong = maPhong;
        this.soSao = soSao;
        this.noiDung = noiDung;
        this.ngayDG = ngayDG;
    }

    public DanhGia(int maDon, int maND, int maPhong, int soSao, String noiDung, String ngayDG) {
        this.maDon = maDon;
        this.maND = maND;
        this.maPhong = maPhong;
        this.soSao = soSao;
        this.noiDung = noiDung;
        this.ngayDG = ngayDG;
    }

    public int getMaDG() {
        return maDG;
    }

    public void setMaDG(int maDG) {
        this.maDG = maDG;
    }

    public int getMaDon() {
        return maDon;
    }

    public void setMaDon(int maDon) {
        this.maDon = maDon;
    }

    public int getMaND() {
        return maND;
    }

    public void setMaND(int maND) {
        this.maND = maND;
    }

    public int getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(int maPhong) {
        this.maPhong = maPhong;
    }

    public int getSoSao() {
        return soSao;
    }

    public void setSoSao(int soSao) {
        this.soSao = soSao;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getNgayDG() {
        return ngayDG;
    }

    public void setNgayDG(String ngayDG) {
        this.ngayDG = ngayDG;
    }

    public String getHoTenNguoiDung() {
        return hoTenNguoiDung;
    }

    public void setHoTenNguoiDung(String hoTenNguoiDung) {
        this.hoTenNguoiDung = hoTenNguoiDung;
    }

    public String getSoPhong() {
        return soPhong;
    }

    public void setSoPhong(String soPhong) {
        this.soPhong = soPhong;
    }
}

