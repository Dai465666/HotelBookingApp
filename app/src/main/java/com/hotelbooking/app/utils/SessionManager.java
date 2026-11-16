package com.hotelbooking.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "HotelBookingSession";
    public static final String KEY_MA_ND = "MA_ND";
    public static final String KEY_VAI_TRO = "VAI_TRO";
    public static final String KEY_HO_TEN = "HO_TEN";
    public static final String KEY_TEN_DANG_NHAP = "TEN_DANG_NHAP";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void luuPhienDangNhap(int maND, String tenDangNhap, String hoTen, String vaiTro) {
        editor.putInt(KEY_MA_ND, maND);
        editor.putString(KEY_TEN_DANG_NHAP, tenDangNhap);
        editor.putString(KEY_HO_TEN, hoTen);
        editor.putString(KEY_VAI_TRO, vaiTro);
        editor.apply();
    }

    public int layMaND() {
        return sharedPreferences.getInt(KEY_MA_ND, -1);
    }

    public String layVaiTro() {
        return sharedPreferences.getString(KEY_VAI_TRO, "KhachHang");
    }

    public String layHoTen() {
        return sharedPreferences.getString(KEY_HO_TEN, "");
    }

    public String layTenDangNhap() {
        return sharedPreferences.getString(KEY_TEN_DANG_NHAP, "");
    }

    public void capNhatHoTen(String hoTenMoi) {
        editor.putString(KEY_HO_TEN, hoTenMoi);
        editor.apply();
    }

    public void dangXuat() {
        editor.clear();
        editor.apply();
    }
}

