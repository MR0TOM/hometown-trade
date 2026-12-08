package com.hometown.common.security;

import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;

/**
 * 当前登录用户上下文。拦截器解析 JWT 后写入，Controller/Service 随时读取，finally 中清理防止线程复用串号。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }

    public static Long userId() {
        return require().getUserId();
    }

    public static Long shopId() {
        return require().getShopId();
    }

    public static boolean isAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && RoleConst.ADMIN.equals(user.getRole());
    }

    public static boolean isSeller() {
        LoginUser user = HOLDER.get();
        return user != null && RoleConst.SELLER.equals(user.getRole());
    }
}