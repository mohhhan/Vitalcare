package com.vitalcare.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Session-based authentication guard preventing unauthenticated access to protected routes.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_PATIENT_ID = "LOGGED_IN_PATIENT_ID";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SESSION_PATIENT_ID) == null) {
            response.sendRedirect("/login?authRequired=true");
            return false;
        }
        return true;
    }
}
