package com.musical.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object userId = session.getAttribute("userId");

        // Admin pages require admin role
        String path = request.getRequestURI();
        if (path.startsWith("/admin/")) {
            if (userId == null) {
                response.sendRedirect("/login");
                return false;
            }
            String role = (String) session.getAttribute("role");
            if (!"admin".equals(role)) {
                response.sendRedirect("/login");
                return false;
            }
            return true;
        }

        // User pages require login
        if (path.startsWith("/favorites") || path.startsWith("/my-reviews")
                || path.startsWith("/watched") || path.startsWith("/profile")
                || path.startsWith("/change-password")
                || path.startsWith("/notifications") || path.startsWith("/comment")
                || path.startsWith("/ai/")) {
            if (userId == null) {
                response.sendRedirect("/login");
                return false;
            }
        }

        return true;
    }
}
