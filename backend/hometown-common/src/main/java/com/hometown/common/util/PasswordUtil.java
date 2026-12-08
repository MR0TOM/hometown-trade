package com.hometown.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 密码摘要工具：SHA-256(password + 固定盐)。
 * 课程项目为便于演示采用固定盐；生产环境应替换为 BCrypt 并加随机盐。
 */
public final class PasswordUtil {

    private static final String SALT = "hometown@2026";

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((rawPassword + SALT).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    public static boolean matches(String rawPassword, String encoded) {
        return encode(rawPassword).equalsIgnoreCase(encoded);
    }
}
