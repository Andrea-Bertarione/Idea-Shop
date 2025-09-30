package com.tweb.ideashop.modules;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.function.Function;

@Component
public class JWT_Verifier {
    private final Key signingKey;

    public JWT_Verifier(@Value("${security.jwt.secret-key}") String keyClean) {
        if (keyClean != null) {
            byte[] keyBytes = io.jsonwebtoken.io.Decoders.BASE64.decode(keyClean);
            this.signingKey = Keys.hmacShaKeyFor(keyBytes);

            return;
        }

        throw new RuntimeException("Key from .env is empty");
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .decryptWith((SecretKey) signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaim(String token, Function<Claims,T> resolver) {
        Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    public boolean isTokenValid(String token, String expectedSubject) {
        Claims claims = extractAllClaims(token);
        boolean notExpired = !claims.getExpiration().before(new java.util.Date());
        return notExpired && expectedSubject.equals(claims.getSubject());
    }
}

