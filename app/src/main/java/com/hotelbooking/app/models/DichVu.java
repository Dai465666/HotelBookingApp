package com.hotelbooking.app.models;

import androidx.annotation.NonNull;
import java.io.Serializable;

public class DichVu implements Serializable {
    private int maDV;
    private String tenDV;
    private double donGia;
    private String donViTinh;
    private String moTa;

    public DichVu() {
    }

    public DichVu(int maDV, String tenDV, double donGia, String donViTinh, String moTa) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.donGia = donGia;
        this.donViTinh = donViTinh;
        this.moTa = moTa;
    }

    public DichVu(String tenDV, double donGia, String donViTinh, String moTa) {
        this.tenDV = tenDV;
        this.donGia = donGia;
        this.donViTinh = donViTinh;
        this.moTa = moTa;
    }

    public int getMaDV() {
        return maDV;
    }

    public void setMaDV(int maDV) {
        this.maDV = maDV;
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

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    @NonNull
    @Override
    public String toString() {
        return tenDV + " (" + (long) donGia + " VNĐ/" + donViTinh + ")";
    }
}

