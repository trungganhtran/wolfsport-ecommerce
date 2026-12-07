package com.wolfsport.wolfsport.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.wolfsport.wolfsport.entity.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Tự đăng nhập lại bằng cookie "ghi nhớ" khi session đã hết hạn. */
@Component
@Order(1)
public class RememberMeFilter extends OncePerRequestFilter {

    private final RememberMeService rememberMeService;

    public RememberMeFilter(RememberMeService rememberMeService) {
        this.rememberMeService = rememberMeService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(SessionUser.KEY) != null;

        if (!loggedIn && rememberMeService.hasCookie(request)) {
            Optional<User> user = rememberMeService.authenticate(request);
            if (user.isPresent()) {
                HttpSession s = request.getSession(true);
                if (!s.isNew()) {
                    request.changeSessionId();
                }
                s.setAttribute(SessionUser.KEY, SessionUser.of(user.get()));
            } else {
                rememberMeService.clear(request, response);
            }
        }
        chain.doFilter(request, response);
    }
}