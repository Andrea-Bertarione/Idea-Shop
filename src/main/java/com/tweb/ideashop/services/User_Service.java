package com.tweb.ideashop.services;

import com.tweb.ideashop.data.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class User_Service {
    private final Map<UUID, User> user_map = new HashMap<>();
    private final Map<String, UUID> email_map = new HashMap<>();
    private final String secret = System.getenv("SECRET_KEY");

    private UUID get_uuid_from_email(String email){
        return email_map.get(email);
    }

    private Key getSigningKey() {
        byte[] keyBytes = this.secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public UUID add_user(String username, String password, String email){
        UUID id = UUID.randomUUID();

        user_map.put(id, new User(id, username, email, password));
        email_map.put(email, id);
        return id;
    }

    public User get_user(UUID id){
        return user_map.get(id);
    }

    public User get_user(String email){
        return user_map.get(get_uuid_from_email(email));
    }

    public User validate_user(String email, String password){
        User user = get_user(email);

        if (user == null || !user.getPassword().equals(password)) {
            throw new RuntimeException("User or password incorrect");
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
                .claim("scope", "user")
                .issuedAt(Date.from(LocalDateTime.now().toInstant(ZoneOffset.ofHours(0))))
                .expiration(Date.from(LocalDateTime.now().plusDays(7).toInstant(ZoneOffset.UTC)))
                .signWith(getSigningKey())
                .compact();
    }
}
