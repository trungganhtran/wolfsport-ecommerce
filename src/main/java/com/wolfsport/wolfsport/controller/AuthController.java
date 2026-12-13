package com.wolfsport.wolfsport.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.wolfsport.wolfsport.config.AuthInterceptor;
import com.wolfsport.wolfsport.config.RememberMeService;
import com.wolfsport.wolfsport.config.SessionUser;
import com.wolfsport.wolfsport.dto.RegisterForm;
import com.wolfsport.wolfsport.entity.User;
import com.wolfsport.wolfsport.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final AuthService authService;
    private final RememberMeService rememberMeService;

    public AuthController(AuthService authService, RememberMeService rememberMeService) {
        this.authService = authService;
        this.rememberMeService = rememberMeService;
    }

    
    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        if (session.getAttribute(SessionUser.KEY) != null) {
            return "redirect:/";
        }
        return "login";
    }

    //nhan du lieu tu login form
    @PostMapping("/login") //postmapping la annotation / /login la duong dan ma phuong thuc nhan du lieu / post la phuong thuc 
    public String login(@RequestParam String email, @RequestParam String password,
            @RequestParam(required = false) String remember,
            HttpServletRequest request, HttpServletResponse response, Model model) {

        //kiem tra user da nhap du thong tin chua
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            model.addAttribute("error", "Vui lòng nhập đầy đủ email và mật khẩu");
            model.addAttribute("email", email); //giup giu lai email ma nguoi dung khong phai nhap lai
            return "login";
        }

        //goi authservice de xac thuc tai khoan
        Optional<User> found = authService.login(email, password);

        //(ktra xem found co chua doi tuong nao khong)neu khong tim thay user -> tra ve trang login va thong bao loi
        if (found.isEmpty()) {
            model.addAttribute("error", "Email hoặc mật khẩu không đúng, hoặc tài khoản không được phép đăng nhập");
            model.addAttribute("email", email);
            return "login";
        }

        //Session là cơ chế giúp server ghi nhớ trạng thái của người dùng giữa nhiều HTTP request.
        //neu tim thay user -> tao session ghi nho nguoi dung
        User user = found.get();
        HttpSession oldSession = request.getSession(true);
        String target = (String) oldSession.getAttribute(AuthInterceptor.REDIRECT_KEY);//ghi nho duong dan cua nguoi dung truoc khi bi chuyen den login
        oldSession.removeAttribute(AuthInterceptor.REDIRECT_KEY);
        
        //day la phan ve bao mat nguoi dung
        request.changeSessionId(); //Đổi mã định danh Session hiện tại. / Hiểu đơn giản: Sau khi đăng nhập thành công, hệ thống đổi Session ID để tránh việc kẻ xấu lợi dụng một Session ID đã biết từ trước để chiếm quyền phiên đăng nhập.
        SessionUser sessionUser = SessionUser.of(user);
        request.getSession().setAttribute(SessionUser.KEY, sessionUser);

        //neu nguoi dung chon ghi nho -> tao cookie ghi nho 
        if (remember != null) {
            rememberMeService.issue(request, response, user);
        } else {
            rememberMeService.clear(request, response);
        }

        //dieu huong den trang phu hop voi phan quyen admin hoac user
        boolean admin = sessionUser.isAdmin(); //Nếu tài khoản có quyền Admin thì admin = true.
        if (isSafeTarget(target) && (admin || !target.startsWith("/admin"))) {
            return "redirect:" + target;
        }
        return admin ? "redirect:/admin" : "redirect:/";
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session, Model model) {
        if (session.getAttribute(SessionUser.KEY) != null) {
            return "redirect:/";
        }
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult result, RedirectAttributes ra) {

        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Mật khẩu nhập lại không khớp");
        }
        if (!result.hasFieldErrors("email") && authService.emailExists(form.getEmail())) {
            result.rejectValue("email", "duplicate", "Email này đã được đăng ký");
        }
        if (result.hasErrors()) {
            return "register";
        }

        authService.register(form);
        ra.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        session.invalidate();// hủy session
        rememberMeService.clear(request, response);// xóa cookie ghi nhớ
        return "redirect:/login?logout";
    }

    private boolean isSafeTarget(String target) {
        return target != null && target.startsWith("/") && !target.startsWith("//");
    }
}