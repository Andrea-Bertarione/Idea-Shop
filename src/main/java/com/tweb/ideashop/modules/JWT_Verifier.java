package com.tweb.ideashop.modules;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.function.Function;

public class JWT_Verifier {
    private final Key signingKey;

    public JWT_Verifier() {
        byte[] keyBytes = io.jsonwebtoken.io.Decoders.BASE64.decode(System.getenv("SECRET_KEY"));
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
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

