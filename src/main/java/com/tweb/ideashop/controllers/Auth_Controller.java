package com.tweb.ideashop.controllers;

import com.tweb.ideashop.data.User;
import com.tweb.ideashop.data.requests.JWT_Register_Request;
import com.tweb.ideashop.data.requests.Login_Request;
import com.tweb.ideashop.data.requests.Register_Request;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class Auth_Controller {
    private final User_Service userService;
    private final JWT_Verifier jwtVerifier;

    public Auth_Controller(User_Service userService,  JWT_Verifier jwtVerifier) {
        this.userService = userService;
        this.jwtVerifier = jwtVerifier;
    }

    @PostMapping("/register")
    public ResponseEntity<Response> register(@RequestBody Register_Request req){
        try {
            UUID id = userService.add_user(req.name, req.password, req.email);
            User user = userService.get_user(id);   

            User userCopy = new User(user.getId(), user.getName(), user.getEmail(), "");
            userCopy.setJWToken(user.getJWToken());
            userCopy.setSubscription(user.getSubscription());

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", id);
            ret.addData("userInstance", userCopy);

            return ResponseEntity.ok(ret);
        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ret);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Response> login(@RequestBody Login_Request req){
        try {
            System.out.println("Request email: " + req.email + " password: " + req.password);
            User user = userService.validate_user(req.email, req.password);
            user.setJWToken(userService.build_jwt(user));

            User userCopy = new User(user.getId(), user.getName(), user.getEmail(), "");
            userCopy.setJWToken(user.getJWToken());
            userCopy.setSubscription(user.getSubscription());

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", user.getId());
            ret.addData("userInstance", userCopy);
            ret.addData("token", user.getJWToken());

            return ResponseEntity.ok(ret);
        }
        catch (Exception e){
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }

    @PostMapping("/oauth2/{registrationId}")
    public ResponseEntity<Response> oauth2(
            @PathVariable("registrationId") String registrationId,
            @RequestBody JWT_Register_Request req
    ) {
        try {
            Response ret = new Response(Status.SUCCESS);
            String token = req.token;

            String subject = jwtVerifier.extractClaimExternal(token).get("sub").asString();
            if (jwtVerifier.isTokenValidExternal(token, subject)) {
                throw new RuntimeException("Token non valido o scaduto");
            }

            String name = jwtVerifier.extractClaimExternal(token).get("name").asString();
            String email = jwtVerifier.extractClaimExternal(token).get("email").asString();

            User user;

            try {
               user = userService.get_user(email);
            }
            catch (Exception e) {
                UUID userId = userService.add_user(name, UUID.randomUUID().toString(), email);
                user = userService.get_user(userId);
            }

            user.addLinkedAccount(registrationId);

            String appJwt = userService.build_jwt(user);
            user.setJWToken(appJwt);

            User userCopy = new User(user.getId(), user.getName(), user.getEmail(), "");
            userCopy.setJWToken(user.getJWToken());
            userCopy.addLinkedAccount(registrationId);
            userCopy.setSubscription(user.getSubscription());

            ret.setStatus(Status.SUCCESS);
            ret.addData("registrationId", registrationId);
            ret.addData("userInstance", userCopy);
            ret.addData("token", appJwt);
            return ResponseEntity.ok(ret);

        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }

}
