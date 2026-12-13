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

import com.wolfsport.wolfsport.config.SessionUser;
import com.wolfsport.wolfsport.dto.CardForm;
import com.wolfsport.wolfsport.entity.Order;
import com.wolfsport.wolfsport.service.PaymentService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/** Toàn bộ /payment/** đã được AuthInterceptor yêu cầu đăng nhập. */
@Controller
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/{orderId}")
    public String form(@PathVariable Long orderId, HttpSession session, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("order", paymentService.findPayableOrder(userId(session), orderId));
            model.addAttribute("cardForm", new CardForm());
            return "payment/pay";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders/" + orderId;
        }
    }

    @PostMapping("/{orderId}")
    public String pay(@PathVariable Long orderId, @Valid @ModelAttribute("cardForm") CardForm form,
            BindingResult result, HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = userId(session);
        Order order;
        try {
            order = paymentService.findPayableOrder(userId, orderId);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders/" + orderId;
        }
        model.addAttribute("order", order);
        if (result.hasErrors()) {
            return "payment/pay";
        }
        try {
            Order paid = paymentService.pay(userId, orderId, form);
            ra.addFlashAttribute("success", "Thanh toán thành công! Mã giao dịch: " + paid.getPaymentRef());
            return "redirect:/orders/" + orderId;
        } catch (IllegalArgumentException e) {
            model.addAttribute("paymentError", e.getMessage());
            return "payment/pay";
        }
    }

    private Long userId(HttpSession session) {
        return ((SessionUser) session.getAttribute(SessionUser.KEY)).id();
    }
}