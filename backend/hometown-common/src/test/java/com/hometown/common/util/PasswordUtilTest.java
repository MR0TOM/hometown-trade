package com.hometown.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 密码摘要工具单元测试：验证固定盐 SHA-256 的确定性与校验逻辑。
 */
@DisplayName("PasswordUtil 密码摘要")
class PasswordUtilTest {

    @Test
    @DisplayName("同一明文多次摘要结果一致")
    void encodeIsDeterministic() {
        assertEquals(PasswordUtil.encode("123456"), PasswordUtil.encode("123456"));
    }

    @Test
    @DisplayName("摘要结果为 64 位十六进制")
    void encodeReturns64Hex() {
        String encoded = PasswordUtil.encode("123456");
        assertEquals(64, encoded.length());
        assertTrue(encoded.matches("[0-9a-f]{64}"));
    }

    @Test
    @DisplayName("与数据库演示数据的摘要一致")
    void encodeMatchesSeedData() {
        assertEquals("362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3",
                PasswordUtil.encode("123456"));
    }

    @Test
    @DisplayName("不同明文摘要不同")
    void differentPasswordDifferentHash() {
        assertNotEquals(PasswordUtil.encode("123456"), PasswordUtil.encode("1234567"));
    }

    @Test
    @DisplayName("matches 校验正确密码与错误密码")
    void matchesCheck() {
        String encoded = PasswordUtil.encode("admin123");
        assertTrue(PasswordUtil.matches("admin123", encoded));
        assertTrue(PasswordUtil.matches("admin123", encoded.toUpperCase()));
        assertFalse(PasswordUtil.matches("admin1234", encoded));
    }
}