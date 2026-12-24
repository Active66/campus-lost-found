package com.campus.lostfound.security;

import com.campus.lostfound.entity.AppUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 保护需要登录的路径；/admin/** 只允许管理员。
 * 未登录时跳转到登录页并通过 next 参数记住原目标。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthContext authContext;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        // 列表页 GET /items 公开；发布 POST /items 必须登录（否则 postedBy 为空、无法管理）
        if (("/items".equals(path) || "/items/".equals(path))
                && "GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        AppUser user = authContext.currentUser(request);
        if (user == null) {
            String query = request.getQueryString();
            String target = query == null ? path : path + "?" + query;
            response.sendRedirect("/login?next=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
            return false;
        }

        if (path.startsWith("/admin") && !user.isAdmin()) {
            response.sendRedirect("/items");
            return false;
        }
        return true;
    }
}
