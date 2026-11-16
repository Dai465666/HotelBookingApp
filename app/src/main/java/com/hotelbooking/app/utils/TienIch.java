package com.hotelbooking.app.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TienIch {

    public static final String DINH_DANG_NGAY = "yyyy-MM-dd";

    public static String bamMatKhauSHA256(String matKhau) {
        if (matKhau == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(matKhau.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi băm mật khẩu SHA-256", e);
        }
    }

    public static String dinhDangTien(double soTien) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(soTien).replace(",", ".") + " VNĐ";
    }

    public static String layNgayHienTai() {
        SimpleDateFormat sdf = new SimpleDateFormat(DINH_DANG_NGAY, Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String layNgayMai() {
        SimpleDateFormat sdf = new SimpleDateFormat(DINH_DANG_NGAY, Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        return sdf.format(calendar.getTime());
    }

    public static int tinhSoDem(String ngayNhan, String ngayTra) {
        SimpleDateFormat sdf = new SimpleDateFormat(DINH_DANG_NGAY, Locale.getDefault());
        sdf.setLenient(false);
        try {
            Date dateNhan = sdf.parse(ngayNhan);
            Date dateTra = sdf.parse(ngayTra);
            if (dateNhan == null || dateTra == null) {
                return 1;
            }
            long diffMillis = dateTra.getTime() - dateNhan.getTime();
            long soDem = TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
            return (int) Math.max(1, soDem);
        } catch (ParseException e) {
            return 1;
        }
    }

    public static boolean kiemTraHopLeNgay(String ngayNhan, String ngayTra) {
        if (ngayNhan == null || ngayTra == null || ngayNhan.trim().isEmpty() || ngayTra.trim().isEmpty()) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DINH_DANG_NGAY, Locale.getDefault());
        sdf.setLenient(false);
        try {
            Date dateNhan = sdf.parse(ngayNhan.trim());
            Date dateTra = sdf.parse(ngayTra.trim());
            if (dateNhan == null || dateTra == null) {
                return false;
            }
            return !dateTra.before(dateNhan);
        } catch (ParseException e) {
            return false;
        }
    }
}

