package com.zhilian.backend.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
            "/api/user/login",
            "/api/user/register",
            "/h2-console"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();

        for (String excluded : EXCLUDED_PATHS) {
            if (path.contains(excluded)) {
                return true;
            }
        }

        String authHeader = request.getHeader("Authorization");

        if (!StringUtils.hasText(authHeader)) {
            sendUnauthorizedResponse(response, "未提供认证令牌");
            return false;
        }

        if (!authHeader.startsWith("Bearer ")) {
            sendUnauthorizedResponse(response, "令牌格式无效");
            return false;
        }

        String token = authHeader.substring(7);

        if (!validateToken(token)) {
            sendUnauthorizedResponse(response, "令牌无效或已过期");
            return false;
        }

        String userId = extractUserIdFromToken(token);
        request.setAttribute("userId", userId);
        request.setAttribute("token", token);

        return true;
    }

    private boolean validateToken(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }

        if (token.startsWith("mock-token-")) {
            try {
                String[] parts = token.substring("mock-token-".length()).split("-");
                Long userId = Long.parseLong(parts[0]);
                return userId > 0;
            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }

    private String extractUserIdFromToken(String token) {
        if (token.startsWith("mock-token-")) {
            try {
                String[] parts = token.substring("mock-token-".length()).split("-");
                return parts[0];
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        String jsonResponse = String.format("{\"code\":401,\"msg\":\"%s\",\"data\":null}", message);
        PrintWriter out = response.getWriter();
        out.write(jsonResponse);
        out.flush();
    }
}
