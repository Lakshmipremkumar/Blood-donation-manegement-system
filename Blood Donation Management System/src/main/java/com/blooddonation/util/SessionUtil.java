package com.blooddonation.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Session helper for checking logged-in user roles.
 */
public final class SessionUtil {

    private SessionUtil() {
    }

    public static HttpSession getSession(HttpServletRequest request) {
        return request.getSession(false);
    }

    public static boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = getSession(request);
        return session != null && session.getAttribute("role") != null;
    }

    public static boolean hasRole(HttpServletRequest request, String role) {
        HttpSession session = getSession(request);
        return session != null && role.equals(session.getAttribute("role"));
    }

    public static Integer getUserId(HttpServletRequest request) {
        HttpSession session = getSession(request);
        if (session == null || session.getAttribute("userId") == null) {
            return null;
        }
        return (Integer) session.getAttribute("userId");
    }
}