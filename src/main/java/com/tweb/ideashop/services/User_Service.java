package com.tweb.ideashop.services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

import com.tweb.ideashop.modules.PasswordEncoderUtil;
import com.tweb.ideashop.persistance.PasswordConverter;
import com.tweb.ideashop.persistance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tweb.ideashop.persistance.entity.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class User_Service {
    private final UserRepository userRepository;
    private final String secret;

    @Autowired
    public User_Service(@Value("${spring.security.oauth2.resourceserver.jwt.secret-key}") String newSecret,  UserRepository userRepository) {
        this.secret = newSecret;
        this.userRepository = userRepository;
    }

    public User userODT(User user) {
        User userCopy = new User();
        userCopy.setId(user.getId());
        userCopy.setName(user.getName());
        userCopy.setEmail(user.getEmail());
        userCopy.setJwtToken(user.getJwtToken());
        userCopy.setSubscription(user.getSubscription());
        userCopy.setAccountActive(user.isAccountActive());

        return userCopy;
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public User validate_user(String email, String password){
        Optional<User> queryResult = userRepository.findByEmail(email);

        if (queryResult.isEmpty()) { throw new RuntimeException("validate_user(): User or password incorrect"); }

        User user = queryResult.get();
        if (!PasswordEncoderUtil.checkPassword(password, user.getPassword())) { throw new RuntimeException("validate_user(): User or password incorrect"); }

        return user;
    }

    public User get_user(String email){
        Optional<User> queryResult = userRepository.findByEmail(email);
        if (queryResult.isEmpty()) { throw new RuntimeException("get_user(email): User not found"); }

        return queryResult.get();
    }

    public User get_user(UUID id){
        Optional<User> queryResult = userRepository.findById(id);
        if (queryResult.isEmpty()) { throw new RuntimeException("get_user(id): User not found"); }

        return queryResult.get();
    }

    public User[] get_users(){
        List<User> queryResult = userRepository.findAll();
        List<User> users = new ArrayList<>();

        for (User user : queryResult) {
            User userCopy = new User();
            userCopy.setId(user.getId());
            userCopy.setName(user.getName());
            userCopy.setEmail(user.getEmail());
            userCopy.setJwtToken(user.getJwtToken());
            users.add(userCopy);
        }

        return users.toArray(new User[0]);
    }

    public void save_user(User user){
        try {
            userRepository.save(user);
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            throw new RuntimeException("save_user(): User already exists");
        }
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
