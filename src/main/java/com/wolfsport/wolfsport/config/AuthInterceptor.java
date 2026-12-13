package com.wolfsport.wolfsport.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
//giong nhu mot nguoi bao ve can phai kiem tra truoc roi moi cho di
public class AuthInterceptor implements HandlerInterceptor {

    public static final String REDIRECT_KEY = "redirectAfterLogin";

    private final boolean adminOnly;

    public AuthInterceptor(boolean adminOnly) {
        this.adminOnly = adminOnly;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SessionUser.KEY);

        //neu chua dang nhap chuyen den form yeu cau dang nhap roi chuyen tro lai ve trang bat dau 
        if (user == null) {
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String target = request.getRequestURI()
                        + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
                request.getSession(true).setAttribute(REDIRECT_KEY, target);
            }
            response.sendRedirect(request.getContextPath() + "/login?required");
            return false;
        }


        if (adminOnly && !user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
