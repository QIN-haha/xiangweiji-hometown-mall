package com.xxgc.mall.web;

import com.xxgc.mall.common.JwtUtil;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.common.RoleConst;
import com.xxgc.mall.common.UserContext;
import io.jsonwebtoken.Claims;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * 解析 JWT，并按路径前缀校验角色。
 *
 * @author 秦建业
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String HTTP_METHOD_OPTIONS = "OPTIONS";
    private static final String API_ADMIN_PREFIX = "/api/admin";
    private static final String API_MERCHANT_PREFIX = "/api/merchant";
    private static final String MERCHANT_APPLY_PATH = "/api/merchant/apply";
    private static final String MERCHANT_SHOP_PATH = "/api/merchant/shop";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TOKEN_HEADER = "token";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (HTTP_METHOD_OPTIONS.equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = resolveToken(request);
        Claims claims = JwtUtil.parseIfValid(token);
        if (claims != null) {
            UserContext.set(new UserContext.LoginUser(
                    ((Number) claims.get("userId")).longValue(),
                    (String) claims.get("username"),
                    (String) claims.get("role"),
                    (String) claims.get("realName")));
        }

        String path = request.getRequestURI();
        String role = UserContext.getRole();
        if (path.startsWith(API_ADMIN_PREFIX)) {
            return requireRole(response, role, RoleConst.ADMIN);
        }
        if (path.startsWith(API_MERCHANT_PREFIX)) {
            if (role == null) {
                return writeUnauthorized(response);
            }
            if (RoleConst.MERCHANT.equals(role) || RoleConst.ADMIN.equals(role)) {
                return true;
            }
            if (isMerchantOnboarding(request.getMethod(), path)) {
                return true;
            }
            return requireRole(response, role, RoleConst.MERCHANT);
        }
        if (requiresLogin(path)) {
            return role != null || writeUnauthorized(response);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean requiresLogin(String path) {
        return path.startsWith("/api/cart")
                || path.startsWith("/api/address")
                || path.startsWith("/api/orders")
                || path.startsWith("/api/favorites")
                || path.startsWith("/api/reviews/my")
                || path.startsWith("/api/auth/me")
                || path.startsWith("/api/auth/profile")
                || path.startsWith("/api/auth/password")
                || path.startsWith("/api/reviews");
    }

    /**
     * 买家在入驻审核通过前需要查询、提交和修改自己的店铺资料。
     */
    private boolean isMerchantOnboarding(String method, String path) {
        if (MERCHANT_APPLY_PATH.equals(path)) {
            return "POST".equalsIgnoreCase(method);
        }
        if (MERCHANT_SHOP_PATH.equals(path)) {
            return "GET".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method);
        }
        return false;
    }

    private boolean requireRole(HttpServletResponse response, String role, String expected) throws Exception {
        if (expected.equals(role)) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"code\":403,\"msg\":\"没有访问权限\",\"data\":null}");
        return false;
    }

    private boolean writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"code\":401,\"msg\":\"登录已过期，请重新登录\",\"data\":null}");
        return false;
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return request.getHeader(TOKEN_HEADER);
    }
}
