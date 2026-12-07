package com.wolfsport.wolfsport.config;

import java.io.IOException;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet Filter chặn truy cập trái phép vào /admin/**.
 * Chưa đăng nhập -> về trang đăng nhập; không phải ADMIN -> 403.
 */
@Component
@Order(2)
public class AdminAccessFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !(path.equals("/admin") || path.startsWith("/admin/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SessionUser.KEY);

        if (user == null) {
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String target = request.getRequestURI()
                        + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
                request.getSession(true).setAttribute(AuthInterceptor.REDIRECT_KEY, target);
            }
            response.sendRedirect(request.getContextPath() + "/login?required");
            return;
        }
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập khu vực quản trị");
            return;
        }
        chain.doFilter(request, response);
    }
}