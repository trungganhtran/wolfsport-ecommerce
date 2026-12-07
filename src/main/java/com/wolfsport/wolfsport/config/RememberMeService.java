package com.wolfsport.wolfsport.config;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.wolfsport.wolfsport.entity.User;
import com.wolfsport.wolfsport.repository.UserRepository;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cookie "Ghi nhớ đăng nhập".
 * Giá trị cookie = base64url( userId : hạnDùng : chữKý ).
 * chữKý = HMAC-SHA256(khóaBíMật, userId : hạnDùng : hashMậtKhẩu).
 * Không lưu mật khẩu trong cookie; đổi mật khẩu thì cookie cũ tự mất hiệu lực.
 */
@Component
public class RememberMeService {

    public static final String COOKIE_NAME = "WOLF_REMEMBER";
    private static final Duration VALIDITY = Duration.ofDays(7);

    private final byte[] secret;
    private final UserRepository userRepository;

    public RememberMeService(@Value("${app.remember-me.secret}") String secret, UserRepository userRepository) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.userRepository = userRepository;
    }

    public void issue(HttpServletRequest request, HttpServletResponse response, User user) {
        long expiry = Instant.now().plus(VALIDITY).getEpochSecond();
        String payload = user.getUserId() + ":" + expiry;
        String signature = sign(payload + ":" + user.getPassword());
        String token = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((payload + ":" + signature).getBytes(StandardCharsets.UTF_8));
        writeCookie(request, response, token, VALIDITY);
    }

    public void clear(HttpServletRequest request, HttpServletResponse response) {
        writeCookie(request, response, "", Duration.ZERO);
    }

    public boolean hasCookie(HttpServletRequest request) {
        return readCookie(request) != null;
    }

    public Optional<User> authenticate(HttpServletRequest request) {
        String token = readCookie(request);
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            if (parts.length != 3) {
                return Optional.empty();
            }
            long userId = Long.parseLong(parts[0]);
            long expiry = Long.parseLong(parts[1]);
            if (expiry < Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            User user = userRepository.findById(userId).orElse(null);
            if (user == null || user.getStatus() == null
                    || !User.STATUS_ACTIVE.equalsIgnoreCase(user.getStatus().trim())) {
                return Optional.empty();
            }
            String expected = sign(parts[0] + ":" + parts[1] + ":" + user.getPassword());
            boolean valid = MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8));
            return valid ? Optional.of(user) : Optional.empty();
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không tạo được chữ ký cookie", e);
        }
    }

    private String readCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (COOKIE_NAME.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    private void writeCookie(HttpServletRequest request, HttpServletResponse response, String value, Duration maxAge) {
        String path = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}