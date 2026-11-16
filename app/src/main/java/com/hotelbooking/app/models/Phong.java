package com.hotelbooking.app.models;

import java.io.Serializable;

public class Phong implements Serializable {
    private int maPhong;
    private String soPhong;
    private int maDM;
    private int tang;
    private double giaMoiDem;
    private int sucChua;
    private String trangThai; // 'Trống', 'Đã đặt', 'Đang ở', 'Bảo trì'
    private String moTa;

    // Trường hỗ trợ hiển thị từ JOIN với bảng DanhMuc
    private String tenDM;

    public Phong() {
    }

    public Phong(int maPhong, String soPhong, int maDM, int tang, double giaMoiDem, int sucChua, String trangThai, String moTa) {
        this.maPhong = maPhong;
        this.soPhong = soPhong;
        this.maDM = maDM;
        this.tang = tang;
        this.giaMoiDem = giaMoiDem;
        this.sucChua = sucChua;
        this.trangThai = trangThai;
        this.moTa = moTa;
    }

    public Phong(String soPhong, int maDM, int tang, double giaMoiDem, int sucChua, String trangThai, String moTa) {
        this.soPhong = soPhong;
        this.maDM = maDM;
        this.tang = tang;
        this.giaMoiDem = giaMoiDem;
        this.sucChua = sucChua;
        this.trangThai = trangThai;
        this.moTa = moTa;
    }

    public int getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(int maPhong) {
        this.maPhong = maPhong;
    }

    public String getSoPhong() {
        return soPhong;
    }

    public void setSoPhong(String soPhong) {
        this.soPhong = soPhong;
    }

    public int getMaDM() {
        return maDM;
    }

    public void setMaDM(int maDM) {
        this.maDM = maDM;
    }

    public int getTang() {
        return tang;
    }

    public void setTang(int tang) {
        this.tang = tang;
    }

    public double getGiaMoiDem() {
        return giaMoiDem;
    }

    public void setGiaMoiDem(double giaMoiDem) {
        this.giaMoiDem = giaMoiDem;
    }

    public int getSucChua() {
        return sucChua;
    }

    public void setSucChua(int sucChua) {
        this.sucChua = sucChua;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTenDM() {
        return tenDM;
    }

    public void setTenDM(String tenDM) {
        this.tenDM = tenDM;
    }
}

