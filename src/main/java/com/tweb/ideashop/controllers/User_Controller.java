package com.tweb.ideashop.controllers;

import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tweb.ideashop.data.User;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class User_Controller {
    private final User_Service userService;
    private final JWT_Verifier jwtVerifier;

    public User_Controller(User_Service userService) {
        this.userService = userService;
        this.jwtVerifier = new JWT_Verifier();
    }
    @GetMapping("/")
    public ResponseEntity<Response> getAllUsers() {
        try {
            Response ret = new Response(Status.SUCCESS);
            ret.addData("userList", userService.get_users());

            return ResponseEntity.ok(ret);
        }
        catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ret);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Response> getUser(@RequestHeader("Authorization") String authHeader) {
        Response ret = new Response(null);
        try {
            // 1. Estrai il token JWT dall’header Authorization: "Bearer <token>"
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("Missing or invalid Authorization header");
            }
            String token = authHeader.substring(7);

            // 2. Verifica token e ottieni subject (UUID)
            String subject = jwtVerifier.extractClaim(token, Claims::getSubject);
            if (!jwtVerifier.isTokenValid(token, subject)) {
                throw new RuntimeException("Invalid or expired token");
            }
            UUID userId = UUID.fromString(subject);

            // 3. Carica utente dal DB
            User user = userService.get_user(userId);
            if (user == null) {
                throw new RuntimeException("User not found");
            }

            // 4. Opzionale: rigenera un nuovo JWT interno
            String newJwt = userService.build_jwt(user);
            user.setJWToken(newJwt);

            // 5. Risposta al client
            ret.setStatus(Status.SUCCESS);
            ret.addData("userInstance", user);
            ret.addData("token", newJwt);
            return ResponseEntity.ok(ret);

        } catch (Exception e) {
            ret.setStatus(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ret);
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<Response> getUser(@PathVariable UUID id) {
        try {
            // Get data from database
            User searchRes = userService.get_user(id);
            if (searchRes != null) {
                Response ret = new Response(Status.SUCCESS);
                ret.addData("id", id);
                ret.addData("userInstance", searchRes);

                return ResponseEntity.ok(ret);
            }

            throw new Exception("No user found");
        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ret);
        }
    }
    
}
