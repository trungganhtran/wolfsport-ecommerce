package com.wolfsport.wolfsport.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Thông tin người nhận khi đặt hàng. */
@Getter
@Setter
public class CheckoutForm {

    @NotBlank(message = "Vui lòng nhập tên người nhận")
    @Size(max = 100, message = "Tên người nhận tối đa 100 ký tự")
    private String receiverName;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại phải gồm 10-11 số, bắt đầu bằng 0")
    private String receiverPhone;

        @NotBlank(message = "Vui lòng chọn tỉnh/thành phố")
    private String province;

    @NotBlank(message = "Vui lòng nhập địa chỉ cụ thể")
    @Size(max = 200, message = "Địa chỉ cụ thể tối đa 200 ký tự")
    private String addressDetail;

    /** Địa chỉ đầy đủ lưu vào cột shipping_address: "địa chỉ cụ thể, tỉnh/thành". */
    public String getShippingAddress() {
        return addressDetail.trim() + ", " + province.trim();
    }

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String note;

    @NotBlank(message = "Vui lòng chọn phương thức thanh toán")
    @Pattern(regexp = "COD|ONLINE", message = "Phương thức thanh toán không hợp lệ")
    private String paymentMethod = "COD";
}