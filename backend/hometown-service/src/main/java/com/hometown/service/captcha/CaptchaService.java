package com.hometown.service.captcha;

import com.hometown.domain.vo.CaptchaVO;
import com.hometown.service.cache.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

/**
 * 图形验证码：4 位字符 + 干扰线，答案存缓存 5 分钟，一次性使用。
 */
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private static final char[] CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final long TTL_SECONDS = 300;

    private final CacheService cacheService;
    private final SecureRandom random = new SecureRandom();

    @Value("${hometown.captcha.enabled:true}")
    private boolean enabled;

    @Value("${hometown.captcha.show-code:false}")
    private boolean showCode;

    public CaptchaVO generate() {
        String code = randomCode();
        String key = UUID.randomUUID().toString().replace("-", "");
        cacheService.set("captcha:" + key, code, TTL_SECONDS);

        CaptchaVO vo = new CaptchaVO();
        vo.setKey(key);
        vo.setEnabled(enabled);
        vo.setImage("data:image/png;base64," + draw(code));
        if (showCode) {
            vo.setCode(code);
        }
        return vo;
    }

    public boolean verify(String key, String code) {
        if (!enabled) {
            return true;
        }
        if (key == null || code == null || code.isBlank()) {
            return false;
        }
        String cached = cacheService.get("captcha:" + key);
        cacheService.delete("captcha:" + key);
        return cached != null && cached.equalsIgnoreCase(code.trim());
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            sb.append(CHARS[random.nextInt(CHARS.length)]);
        }
        return sb.toString();
    }

    private String draw(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(247, 243, 235));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setStroke(new BasicStroke(1.2f));
            for (int i = 0; i < 6; i++) {
                g.setColor(new Color(180 + random.nextInt(50), 160 + random.nextInt(60), 140 + random.nextInt(60)));
                g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT), random.nextInt(WIDTH), random.nextInt(HEIGHT));
            }
            g.setFont(new Font("Consolas", Font.BOLD, 28));
            for (int i = 0; i < code.length(); i++) {
                g.setColor(new Color(60 + random.nextInt(60), 70 + random.nextInt(40), 40 + random.nextInt(40)));
                int x = 12 + i * 26;
                int y = 30 + random.nextInt(5) - 2;
                g.drawString(String.valueOf(code.charAt(i)), x, y);
            }
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("验证码生成失败", e);
        }
    }

    public String peekCode(String key) {
        return cacheService.get("captcha:" + key);
    }
}

