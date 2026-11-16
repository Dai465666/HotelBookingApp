package com.hotelbooking.app.models;

import androidx.annotation.NonNull;
import java.io.Serializable;

public class DanhMuc implements Serializable {
    private int maDM;
    private String tenDM;
    private String moTa;

    public DanhMuc() {
    }

    public DanhMuc(int maDM, String tenDM, String moTa) {
        this.maDM = maDM;
        this.tenDM = tenDM;
        this.moTa = moTa;
    }

    public DanhMuc(String tenDM, String moTa) {
        this.tenDM = tenDM;
        this.moTa = moTa;
    }

    public int getMaDM() {
        return maDM;
    }

    public void setMaDM(int maDM) {
        this.maDM = maDM;
    }

    public String getTenDM() {
        return tenDM;
    }

    public void setTenDM(String tenDM) {
        this.tenDM = tenDM;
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
        return tenDM != null ? tenDM : "";
    }
}

