package com.arati.portfolio.tasks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
/**
 * Demo token auth (JWT-style): base64(email:expiry) + "." + HMAC-SHA256 signature.
 * Real production systems should use a proper JWT library and BCrypt password hashing.
 */
@Service
public class AuthService {
    private final AppUserRepository users;
    private final String secret;
    public AuthService(AppUserRepository users, @Value("${auth.secret:demo-secret-change-me}") String secret) {
        this.users = users; this.secret = secret;
    }
    public AppUser register(String email, String password) {
        if (users.findByEmail(email).isPresent()) throw new IllegalStateException("Email already registered");
        return users.save(new AppUser(email, hash(password)));
    }
    public String login(String email, String password) {
        AppUser user = users.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!user.getPasswordHash().equals(hash(password))) throw new IllegalArgumentException("Invalid credentials");
        long expiry = Instant.now().plusSeconds(3600).getEpochSecond();
        String payload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString((email + ":" + expiry).getBytes(StandardCharsets.UTF_8));
        return payload + "." + sign(payload);
    }
    /** Returns the email inside a valid token, or null if invalid/expired. */
    public String verify(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 2 || !sign(parts[0]).equals(parts[1])) return null;
            String decoded = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] fields = decoded.split(":");
            if (Long.parseLong(fields[1]) < Instant.now().getEpochSecond()) return null;
            return fields[0];
        } catch (Exception e) { return null; }
    }
    private String hash(String password) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest((secret + password).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
