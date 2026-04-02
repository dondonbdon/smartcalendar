package dev.bti.smart_calendar.common.domain;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtService {

    private final SecretKey signingKey;
    private final long accessTokenExpirationMs;

    private static final String TYPE_CLAIM = "type";
    private static final String DEVICE_ID_CLAIM = "deviceId";
    private static final String ACCESS = "access";

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration-ms:900000}") long accessTokenExpirationMs // 15 min
    ) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    // ========================
    // TOKEN CREATION
    // ========================

    public String createAccessToken(String userId, String deviceId) {
        return Jwts.builder()
                .subject(userId)
                .claim(TYPE_CLAIM, ACCESS)
                .claim(DEVICE_ID_CLAIM, deviceId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public String createRefreshToken() {
        // Generates a simple, cryptographically strong UUID for stateful tracking
        return UUID.randomUUID().toString();
    }

    // ========================
    // CLAIM EXTRACTION (Access Tokens Only)
    // ========================

    public String extractUserId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractDeviceId(String token) {
        return extractClaim(token, claims -> claims.get(DEVICE_ID_CLAIM, String.class));
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }


    // ========================
    // VALIDATION (Access Tokens Only)
    // ========================

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String type = claims.get(TYPE_CLAIM, String.class);
            return ACCESS.equals(type) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    // ========================
    // INTERNAL
    // ========================

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }
}