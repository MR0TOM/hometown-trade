package com.hometown.common.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * JWT 工具单元测试：签发、解析、篡改与过期。
 */
@DisplayName("JwtUtil 令牌签发与解析")
class JwtUtilTest {

    private static final String SECRET = "hometown-trade-platform-jwt-secret-key-2026";

    private JwtUtil jwtUtil;
    private LoginUser loginUser;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, 720);
        loginUser = new LoginUser();
        loginUser.setUserId(2L);
        loginUser.setUsername("buyer01");
        loginUser.setNickname("张小雨");
        loginUser.setRole("USER");
    }

    @Test
    @DisplayName("签发后可解析出全部声明")
    void generateAndParse() {
        String token = jwtUtil.generate(loginUser);
        assertNotNull(token);

        LoginUser parsed = jwtUtil.parse(token);
        assertEquals(2L, parsed.getUserId());
        assertEquals("buyer01", parsed.getUsername());
        assertEquals("张小雨", parsed.getNickname());
        assertEquals("USER", parsed.getRole());
        assertNull(parsed.getShopId());
    }

    @Test
    @DisplayName("商家令牌携带 shopId")
    void parseShopId() {
        loginUser.setRole("SELLER");
        loginUser.setShopId(3L);
        LoginUser parsed = jwtUtil.parse(jwtUtil.generate(loginUser));
        assertEquals(3L, parsed.getShopId());
        assertEquals("SELLER", parsed.getRole());
    }

    @Test
    @DisplayName("有效期按分钟换算为毫秒")
    void expireMillis() {
        assertEquals(720 * 60 * 1000L, jwtUtil.getExpireMillis());
    }

    @Test
    @DisplayName("令牌被篡改时解析失败")
    void tamperedTokenRejected() {
        String token = jwtUtil.generate(loginUser);
        String tampered = token.substring(0, token.length() - 3) + "abc";
        assertThrows(JwtException.class, () -> jwtUtil.parse(tampered));
    }

    @Test
    @DisplayName("使用其它密钥签发的令牌不可信")
    void otherSecretRejected() {
        JwtUtil other = new JwtUtil("another-secret-key-for-test-only-1234567890", 720);
        String token = other.generate(loginUser);
        assertThrows(JwtException.class, () -> jwtUtil.parse(token));
    }
}