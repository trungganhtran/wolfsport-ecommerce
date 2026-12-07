package com.wolfsport.wolfsport.util;

import java.util.List;
import java.util.Locale;

/** Danh sách 34 tỉnh, thành phố của Việt Nam (từ 1/7/2025). */
public final class VietnamProvinces {

    public static final List<String> NAMES = List.of(
            "An Giang", "Bắc Ninh", "Cà Mau", "Cao Bằng", "Cần Thơ", "Đà Nẵng",
            "Đắk Lắk", "Điện Biên", "Đồng Nai", "Đồng Tháp", "Gia Lai", "Hà Nội",
            "Hà Tĩnh", "Hải Phòng", "Hưng Yên", "Huế", "Khánh Hòa", "Lai Châu",
            "Lâm Đồng", "Lạng Sơn", "Lào Cai", "Nghệ An", "Ninh Bình", "Phú Thọ",
            "Quảng Ngãi", "Quảng Ninh", "Quảng Trị", "Sơn La", "Tây Ninh", "Thái Nguyên",
            "Thanh Hóa", "TP. Hồ Chí Minh", "Tuyên Quang", "Vĩnh Long");

    private VietnamProvinces() {
    }

    /** Kiểm tra tên tỉnh/thành có nằm trong danh sách không (chống sửa dữ liệu gửi lên). */
    public static boolean isValid(String name) {
        return name != null && NAMES.contains(name.trim());
    }

    /**
     * Tách địa chỉ đã lưu thành [địa chỉ cụ thể, tỉnh/thành] để điền sẵn vào form.
     * Địa chỉ không nhận ra tỉnh nào thì toàn bộ được đưa vào phần địa chỉ cụ thể.
     */
    public static String[] split(String address) {
        if (address == null || address.isBlank()) {
            return new String[] { "", null };
        }
        String a = address.trim();
        String lower = a.toLowerCase(Locale.ROOT);
        for (String p : NAMES) {
            String pl = p.toLowerCase(Locale.ROOT);
            if (lower.equals(pl)) {
                return new String[] { "", p };
            }
            if (lower.endsWith(", " + pl)) {
                return new String[] { a.substring(0, a.length() - p.length() - 2).trim(), p };
            }
        }
        return new String[] { a, null };
    }
}