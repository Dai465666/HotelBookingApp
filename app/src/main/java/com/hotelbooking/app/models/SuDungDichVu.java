package com.hotelbooking.app.models;

import java.io.Serializable;

public class SuDungDichVu implements Serializable {
    private int maSD;
    private int maDon;
    private int maDV;
    private int soLuong;
    private double thanhTien;
    private String ngaySuDung;

    // Trường hỗ trợ hiển thị từ JOIN với DichVu
    private String tenDV;
    private double donGia;
    private String donViTinh;

    public SuDungDichVu() {
    }

    public SuDungDichVu(int maSD, int maDon, int maDV, int soLuong, double thanhTien, String ngaySuDung) {
        this.maSD = maSD;
        this.maDon = maDon;
        this.maDV = maDV;
        this.soLuong = soLuong;
        this.thanhTien = thanhTien;
        this.ngaySuDung = ngaySuDung;
    }

    public SuDungDichVu(int maDon, int maDV, int soLuong, double thanhTien, String ngaySuDung) {
        this.maDon = maDon;
        this.maDV = maDV;
        this.soLuong = soLuong;
        this.thanhTien = thanhTien;
        this.ngaySuDung = ngaySuDung;
    }

    public int getMaSD() {
        return maSD;
    }

    public void setMaSD(int maSD) {
        this.maSD = maSD;
    }

    public int getMaDon() {
        return maDon;
    }

    public void setMaDon(int maDon) {
        this.maDon = maDon;
    }

    public int getMaDV() {
        return maDV;
    }

    public void setMaDV(int maDV) {
        this.maDV = maDV;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(double thanhTien) {
        this.thanhTien = thanhTien;
    }

    public String getNgaySuDung() {
        return ngaySuDung;
    }

    public void setNgaySuDung(String ngaySuDung) {
        this.ngaySuDung = ngaySuDung;
    }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        this.donGia = donGia;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }
}

