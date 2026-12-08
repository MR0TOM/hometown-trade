package com.hometown.web.security;

import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.common.security.JwtUtil;
import com.hometown.common.security.LoginUser;
import com.hometown.common.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * JWT 登录拦截器：
 * 1) 有 token 就解析并写入 UserContext（游客访问公开接口时忽略异常）；
 * 2) 非公开接口没有有效 token 直接返回 401；
 * 3) 标注 @RequireRole 的接口校验角色，不匹配返回 403。
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        String token = resolveToken(request);
        if (StringUtils.hasText(token)) {
            try {
                LoginUser user = jwtUtil.parse(token);
                UserContext.set(user);
            } catch (Exception ignored) {
                UserContext.clear();
            }
        }

        boolean isPublic = isPublicRequest(request);
        if (UserContext.get() == null) {
            if (isPublic) {
                return true;
            }
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null) {
            String role = UserContext.get().getRole();
            boolean allowed = Arrays.asList(requireRole.value()).contains(role);
            if (!allowed) {
                throw new BizException(ResultCode.FORBIDDEN);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return request.getHeader("X-Token");
    }

    private boolean isPublicRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();
        if (uri.startsWith("/api/auth/login") || uri.startsWith("/api/auth/register")
                || uri.startsWith("/api/auth/captcha")) {
            return true;
        }
        if ("GET".equals(method)) {
            return uri.startsWith("/api/products")
                    || uri.startsWith("/api/categories")
                    || uri.startsWith("/api/shops")
                    || uri.startsWith("/api/reviews")
                    || uri.equals("/api/home");
        }
        return false;
    }
}
