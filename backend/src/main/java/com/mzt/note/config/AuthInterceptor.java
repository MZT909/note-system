package com.mzt.note.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mzt.note.common.Result;
import com.mzt.note.util.JwtUtil;
import com.mzt.note.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 登录鉴权拦截器：从请求头 Authorization 中解析 JWT，得到当前登录用户 ID
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            return writeUnauthorized(response);
        }

        try {
            Integer userId = jwtUtil.parseUserId(authorization.substring(7));
            UserContext.set(userId);
            return true;
        } catch (Exception e) {
            return writeUnauthorized(response);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束后清理，防止线程复用导致用户信息串号
        UserContext.clear();
    }

    private boolean writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getOutputStream().write(
                objectMapper.writeValueAsString(Result.error(401, "未登录或登录已过期"))
                        .getBytes(StandardCharsets.UTF_8));
        return false;
    }
}
