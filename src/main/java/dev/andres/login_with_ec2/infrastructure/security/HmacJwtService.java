package dev.andres.login_with_ec2.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.andres.login_with_ec2.application.port.out.TokenServicePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@Component
public class HmacJwtService implements TokenServicePort {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private final ObjectMapper mapper;
    private final byte[] secret;
    private final long expirationSeconds;

    public HmacJwtService(ObjectMapper mapper,
                          @Value("${app.jwt.secret}") String secret,
                          @Value("${app.jwt.expiration-seconds:3600}") long expirationSeconds) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalArgumentException("JWT secret debe tener al menos 32 bytes");
        this.mapper = mapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
    }

    @Override public String issue(String username) {
        try {
            String header = encode(Map.of("alg", "HS256", "typ", "JWT"));
            String payload = encode(Map.of("sub", username, "iat", Instant.now().getEpochSecond(), "exp", Instant.now().getEpochSecond() + expirationSeconds));
            String unsigned = header + "." + payload;
            return unsigned + "." + ENCODER.encodeToString(sign(unsigned));
        } catch (Exception e) { throw new IllegalStateException("No se pudo emitir el token", e); }
    }

    @Override public Optional<String> subject(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return Optional.empty();
            String header = new String(DECODER.decode(parts[0]), StandardCharsets.UTF_8);
            if (!mapper.readTree(header).path("alg").asText().equals("HS256")) return Optional.empty();
            byte[] expected = sign(parts[0] + "." + parts[1]);
            if (!java.security.MessageDigest.isEqual(expected, DECODER.decode(parts[2]))) return Optional.empty();
            var claims = mapper.readTree(new String(DECODER.decode(parts[1]), StandardCharsets.UTF_8));
            if (claims.path("exp").asLong(0) <= Instant.now().getEpochSecond()) return Optional.empty();
            String subject = claims.path("sub").asText("");
            return subject.isBlank() ? Optional.empty() : Optional.of(subject);
        } catch (Exception e) { return Optional.empty(); }
    }

    private String encode(Object value) throws Exception { return ENCODER.encodeToString(mapper.writeValueAsBytes(value)); }
    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
    }
}
