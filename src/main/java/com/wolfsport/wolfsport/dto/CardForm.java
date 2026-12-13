package com.wolfsport.wolfsport.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Thông tin thẻ nhập ở trang thanh toán giả lập. Chỉ tồn tại trong một yêu cầu, KHÔNG lưu vào DB. */
@Getter
@Setter
public class CardForm {

    @NotBlank(message = "Vui lòng nhập số thẻ")
    @Pattern(regexp = "^[0-9 ]{13,23}$", message = "Số thẻ gồm 13-19 chữ số")
    private String cardNumber;

    @NotBlank(message = "Vui lòng nhập tên chủ thẻ")
    @Size(max = 60, message = "Tên chủ thẻ tối đa 60 ký tự")
    private String cardHolder;

    @NotBlank(message = "Vui lòng nhập ngày hết hạn")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{2}$", message = "Ngày hết hạn có dạng MM/YY, ví dụ 12/30")
    private String expiry;

    @NotBlank(message = "Vui lòng nhập mã CVV")
    @Pattern(regexp = "^\\d{3}$", message = "CVV gồm 3 chữ số")
    private String cvv;
}