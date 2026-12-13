package com.wolfsport.wolfsport.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import com.wolfsport.wolfsport.util.VietnamProvinces;
import com.wolfsport.wolfsport.config.SessionUser;
import com.wolfsport.wolfsport.dto.CheckoutForm;
import com.wolfsport.wolfsport.entity.Cart;
import com.wolfsport.wolfsport.entity.Order;
import com.wolfsport.wolfsport.service.CartService;
import com.wolfsport.wolfsport.service.OrderService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/** dat hang, xem, huy don hang */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @ModelAttribute("provinces")
    public List<String> provinces() {
        return VietnamProvinces.NAMES;
    }

    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = userId(session);
        Cart cart = cartService.getCart(userId);
        if (cart.getItems().isEmpty()) {
            ra.addFlashAttribute("error", "Giỏ hàng đang trống");
            return "redirect:/cart";
        }
        model.addAttribute("cart", cart);
        model.addAttribute("checkoutForm", orderService.buildCheckoutForm(userId));
        return "orders/checkout";
    }

    // checkout dat hang
    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("checkoutForm") CheckoutForm form, BindingResult result,
            HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = userId(session);
        if (!result.hasFieldErrors("province") && !VietnamProvinces.isValid(form.getProvince())) {
            result.rejectValue("province", "invalid", "Tỉnh/thành phố không hợp lệ");
        }
        if (result.hasErrors()) {
            model.addAttribute("cart", cartService.getCart(userId));
            return "orders/checkout";
        }
        try {
            Order order = orderService.placeOrder(userId, form);
            if (Order.PAYMENT_ONLINE.equals(order.getPaymentMethod())) {
                ra.addFlashAttribute("success",
                        "Đã tạo đơn hàng #" + order.getOrderId() + ". Vui lòng thanh toán để hoàn tất.");
                return "redirect:/payment/" + order.getOrderId();
            }
            ra.addFlashAttribute("success", "Đặt hàng thành công! Mã đơn hàng của bạn là #" + order.getOrderId());
            return "redirect:/orders/" + order.getOrderId();
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    // lich su don hang
    @GetMapping
    public String list(HttpSession session, Model model) {
        model.addAttribute("orders", orderService.findByUser(userId(session)));
        return "orders/list";
    }

    // xem chi tiet don hang
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("order", orderService.findOwnedOrder(userId(session), id));
            return "orders/detail";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders";
        }
    }

    /** Khách tự hủy đơn khi còn chờ xác nhận. */
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            orderService.cancelByCustomer(userId(session), id);
            ra.addFlashAttribute("success", "Đã hủy đơn hàng #" + id);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    private Long userId(HttpSession session) {
        return ((SessionUser) session.getAttribute(SessionUser.KEY)).id();
    }
}