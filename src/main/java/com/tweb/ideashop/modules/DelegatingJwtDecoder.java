package com.tweb.ideashop.modules;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.util.Map;

public class DelegatingJwtDecoder implements JwtDecoder {
    private final JWT_Verifier jwtVerifier;
    private final Map<String, JwtDecoder> decoders;

    public DelegatingJwtDecoder(Map<String, JwtDecoder> decoders,  JWT_Verifier jwtVerifier) {
        this.decoders = decoders;
        this.jwtVerifier = jwtVerifier;
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        String provider = this.jwtVerifier.extractIssuer(token);
        JwtDecoder decoder = decoders.get(provider);

        if (decoder == null) {
            throw new JwtException("Decoder not found for provider " + provider);
        }

        return decoder.decode(token);
    }
}
