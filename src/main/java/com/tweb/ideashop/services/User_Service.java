package com.tweb.ideashop.services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tweb.ideashop.data.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class User_Service {
    private final Map<UUID, User> user_map = new HashMap<>();
    private final Map<String, UUID> email_map = new HashMap<>();
    private final String secret;

    public User_Service(@Value("${spring.security.oauth2.resourceserver.jwt.secret-key}") String newSecret) {
        this.secret = newSecret;
    }

    private UUID get_uuid_from_email(String email){
        return email_map.get(email);
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public UUID add_user(String username, String password, String email){
        if (email_map.containsKey(email)) {
            throw new RuntimeException("add_user(): Email already exists");
        }
        UUID id = UUID.randomUUID();

        user_map.put(id, new User(id, username, email, password));
        email_map.put(email, id);
        return id;
    }

    public User get_user(UUID id){
        System.out.println("Searching for user with id: " + id);
        User user = user_map.get(id);
        if (user == null) {
            throw new RuntimeException("get_user(): User not found");
        }
        return user;
    }

    public User get_user(String email){
        System.out.println("Searching for user with email: " + email);
        return this.get_user(this.get_uuid_from_email(email));
    }

    public User validate_user(String email, String password){
        User user = get_user(email);

        if (user == null || !user.getPassword().equals(password)) {
            throw new RuntimeException("validate_user(): User or password incorrect");
        }

        return user;
    }

    public User[] get_users(){
        return user_map.values().toArray(new User[0]);
    }

    public String build_jwt(User user){
        return Jwts.builder()
                .issuer("Berta-Forge")
                .subject(user.getName())
                .claim("id", user.getId())
                .claim("scope", "ROLE_USER")
                .issuedAt(Date.from(LocalDateTime.now().toInstant(ZoneOffset.ofHours(0))))
                .expiration(Date.from(LocalDateTime.now().plusDays(7).toInstant(ZoneOffset.UTC)))
                .signWith(getSigningKey())
                .compact();
    }
}
