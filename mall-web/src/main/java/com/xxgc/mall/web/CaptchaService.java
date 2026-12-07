package com.xxgc.mall.web;

import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 算术验证码，内存保存 5 分钟。
 *
 * @author 秦建业
 */
@Service
public class CaptchaService {

    private static final int DISTRACTION_LINE_COUNT = 6;
    private static final long TTL_MILLIS = 5 * 60 * 1000L;
    private final Map<String, Captcha> store = new ConcurrentHashMap<>();

    /** 本地接口联调时可临时置为 false，正式演示保持开启 */
    @Value("${mall.captcha.enabled:true}")
    private boolean enabled;

    public Captcha create() {
        int a = ThreadLocalRandom.current().nextInt(1, 10);
        int b = ThreadLocalRandom.current().nextInt(1, 10);
        String key = UUID.randomUUID().toString().replace("-", "");
        store.put(key, new Captcha(String.valueOf(a + b), System.currentTimeMillis() + TTL_MILLIS));
        return new Captcha(key, render(a, b), a + b);
    }

    public void verify(String key, String code) {
        if (!enabled) {
            return;
        }
        if (key == null || code == null) {
            throw new BizException(ResultCode.CAPTCHA_ERROR);
        }
        Captcha captcha = store.remove(key);
        if (captcha == null || captcha.expireAt < System.currentTimeMillis()
                || !String.valueOf(captcha.answer).equals(code.trim())) {
            throw new BizException(ResultCode.CAPTCHA_ERROR);
        }
    }

    private String render(int a, int b) {
        int width = 128;
        int height = 44;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(249, 245, 236));
            g.fillRect(0, 0, width, height);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < DISTRACTION_LINE_COUNT; i++) {
                g.setColor(new Color(180 + random.nextInt(50), 160 + random.nextInt(60), 130 + random.nextInt(60)));
                g.drawLine(random.nextInt(width), random.nextInt(height), random.nextInt(width), random.nextInt(height));
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 24));
            g.setColor(new Color(112, 32, 38));
            g.drawString(a + " + " + b + " = ?", 12, 31);
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("验证码生成失败", e);
        }
    }

    public static class Captcha {
        public String key;
        public String image;
        public int answer;
        private long expireAt;

        Captcha(String key, String image, int answer) {
            this.key = key;
            this.image = image;
            this.answer = answer;
        }

        Captcha(String answer, long expireAt) {
            this.answer = Integer.parseInt(answer);
            this.expireAt = expireAt;
        }
    }
}
