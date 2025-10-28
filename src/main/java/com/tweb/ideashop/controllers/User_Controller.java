package com.tweb.ideashop.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tweb.ideashop.persistance.entity.User;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;

import io.jsonwebtoken.Claims;

@RestController
@RequestMapping("/users")
public class User_Controller {
    private final User_Service userService;
    private final JWT_Verifier jwtVerifier;

    public User_Controller(User_Service userService,  JWT_Verifier jwtVerifier) {
        this.userService = userService;
        this.jwtVerifier = jwtVerifier;
    }

    private User userODT(User user) {
        User userCopy = new User();
        userCopy.setId(user.getId());
        userCopy.setName(user.getName());
        userCopy.setEmail(user.getEmail());
        userCopy.setJwtToken(user.getJwtToken());
        userCopy.setSubscription(user.getSubscription());

        return userCopy;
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
        try {
            Response ret = new Response(Status.SUCCESS);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("Missing or invalid Authorization header");
            }
            String token = authHeader.substring(7);

            String subject = jwtVerifier.extractClaim(token, Claims::getSubject);
            if (jwtVerifier.isTokenValid(token, subject)) {
                throw new RuntimeException("Invalid or expired token");
            }

            UUID userId = UUID.fromString(jwtVerifier.extractClaim( token,
                    claims -> claims.get("id", String.class)
            ));

            User user = userService.get_user(userId);

            String newJwt = userService.build_jwt(user);
            user.setJwtToken(newJwt);
            
            ret.setStatus(Status.SUCCESS);
            ret.addData("userInstance", userODT(user));
            ret.addData("token", newJwt);
            return ResponseEntity.ok(ret);

        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ret);
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<Response> getUser(@PathVariable UUID id) {
        try {
            Response ret = new Response(Status.SUCCESS);

            User user = userService.get_user(id);

            ret.addData("id", id);
            ret.addData("userInstance", userODT(user));

            return ResponseEntity.ok(ret);
        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ret);
        }
    }
    
}
