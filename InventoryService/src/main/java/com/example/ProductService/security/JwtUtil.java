package com.example.ProductService.security;

import com.example.ProductService.enums.JwtTokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

@Component
public class JwtUtil {

    private final Key secretKey;
    private final Clock clock;

    public JwtUtil(@Value("${security.secret-key}") String secretKey, Clock clock) {
        this.clock = clock;
        byte[] decode = Decoders.BASE64.decode(secretKey);
        this.secretKey = Keys.hmacShaKeyFor(decode);
    }

    public JwtTokenType extractTokenType(String token) {
        return JwtTokenType.valueOf(extractClaim(token, claims -> claims.get("tokenType", String.class)));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public List<String> extractRoles(String token) {
        return extractClaim(token, claims -> claims.get("roles", List.class));
    }

    public boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(Date.from(Instant.now(clock)));
    }

    private<T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        return claimResolver.apply(extractAllClaims(token));
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}
