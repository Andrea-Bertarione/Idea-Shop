package com.tweb.ideashop.modules;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
public class JWT_Verifier {
    private final SecretKey signingKey;

    public JWT_Verifier(@Value("${spring.security.oauth2.resourceserver.jwt.secret-key}") String secret) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // This doesn't check for a sign
    public String extractIssuer(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);

            return jwt.getIssuer();
        } catch (Exception e) {
            throw new RuntimeException("Can't get Issuer without signing", e);
        }
    }


    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Map<String, Claim> extractAllClaimsExternal(String token) {
        DecodedJWT jwt = JWT.decode(token);

        return jwt.getClaims();
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    public Map<String, Claim> extractClaimExternal(String token) {
        return extractAllClaimsExternal(token);
    }

    public boolean isTokenValid(String token, String expectedSubject) {
        Claims claims = extractAllClaims(token);
        boolean notExpired = !claims.getExpiration().before(new Date());
        return !notExpired || !expectedSubject.equals(claims.getSubject());
    }

    public boolean isTokenValidExternal(String token, String expectedSubject) {
        Map<String, Claim> claims = extractAllClaimsExternal(token);
        boolean notExpired = !claims.get("exp").asDate().before(new Date());
        return !notExpired || !expectedSubject.equals(claims.get("sub").asString());
    }
}

