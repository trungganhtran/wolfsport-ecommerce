package com.wolfsport.wolfsport.service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wolfsport.wolfsport.dto.CardForm;
import com.wolfsport.wolfsport.entity.Order;
import com.wolfsport.wolfsport.repository.OrderRepository;

/** Cổng thanh toán GIẢ LẬP: không có tiền thật và không lưu số thẻ. */
@Service
@Transactional
public class PaymentService {

    private static final String CARD_DECLINED = "4000000000000002"; // thẻ test: bị từ chối
    private static final String CARD_NO_FUNDS = "4000000000009995"; // thẻ test: không đủ số dư
    private static final DateTimeFormatter REF_FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmss");

    private final OrderRepository orderRepository;

    public PaymentService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /** Lấy đơn của chính khách và phải còn thanh toán được. */
    @Transactional(readOnly = true)
    public Order findPayableOrder(Long userId, Long orderId) {
        Order order = orderRepository.findDetailByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));
        if (!order.getUser().getUserId().equals(userId)) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }
        if (!order.isPayableOnline()) {
            throw new IllegalArgumentException("Đơn hàng này không cần hoặc không thể thanh toán online");
        }
        return order;
    }

    /** Giả lập thanh toán. Lỗi thì ném IllegalArgumentException, đơn vẫn ở trạng thái chưa thanh toán. */
    public Order pay(Long userId, Long orderId, CardForm card) {
        Order order = findPayableOrder(userId, orderId);

        String number = card.getCardNumber().replaceAll("\\s", "");
        if (number.length() < 13 || number.length() > 19 || !luhnValid(number)) {
            throw new IllegalArgumentException("Số thẻ không hợp lệ");
        }
        String[] parts = card.getExpiry().split("/");
        YearMonth expiry = YearMonth.of(2000 + Integer.parseInt(parts[1]), Integer.parseInt(parts[0]));
        if (expiry.isBefore(YearMonth.now())) {
            throw new IllegalArgumentException("Thẻ đã hết hạn");
        }
        if (CARD_DECLINED.equals(number)) {
            throw new IllegalArgumentException("Thẻ bị ngân hàng từ chối (thẻ test mô phỏng giao dịch thất bại)");
        }
        if (CARD_NO_FUNDS.equals(number)) {
            throw new IllegalArgumentException("Tài khoản không đủ số dư (thẻ test mô phỏng)");
        }

        LocalDateTime now = LocalDateTime.now();
        order.setPaymentStatus(Order.PAYMENT_PAID);
        order.setPaidAt(now);
        order.setPaymentRef("WS" + now.format(REF_FORMAT)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        return order;
    }

    /** Thuật toán Luhn: kiểm tra số thẻ có đúng định dạng không. */
    private static boolean luhnValid(String digits) {
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }
}