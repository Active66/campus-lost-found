package com.campus.lostfound.security;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.repository.AppUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 基于 HttpSession 的当前登录用户上下文 */
@Component
@RequiredArgsConstructor
public class AuthContext {

    public static final String SESSION_USER_ID = "campus.currentUserId";

    private final AppUserRepository userRepository;

    public AppUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(SESSION_USER_ID);
        if (!(value instanceof Long userId)) {
            return null;
        }
        return userRepository.findById(userId).orElse(null);
    }

    public void login(HttpServletRequest request, AppUser user) {
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_USER_ID, user.getId());
    }

    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_USER_ID);
        }
    }

    public boolean isAdmin(HttpServletRequest request) {
        AppUser user = currentUser(request);
        return user != null && user.isAdmin();
    }
}
