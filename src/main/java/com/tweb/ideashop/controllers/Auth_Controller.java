package com.tweb.ideashop.controllers;

import com.tweb.ideashop.persistance.entity.User;
import com.tweb.ideashop.data.requests.JWT_Register_Request;
import com.tweb.ideashop.data.requests.Login_Request;
import com.tweb.ideashop.data.requests.Register_Request;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;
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

    private User userODT(User user) {
        User userCopy = new User();
        userCopy.setId(user.getId());
        userCopy.setName(user.getName());
        userCopy.setEmail(user.getEmail());
        userCopy.setJwtToken(user.getJwtToken());
        userCopy.setSubscription(user.getSubscription());

        return userCopy;
    }

    @PostMapping("/register")
    public ResponseEntity<Response> register(@RequestBody Register_Request req){
        try {
            User user = new User();
            user.setName(req.name);
            user.setEmail(req.email);
            user.setPassword(req.password);

            userService.save_user(user);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", user.getId());
            ret.addData("userInstance", userODT(user));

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
            User user = userService.validate_user(req.email, req.password);
            user.setJwtToken(userService.build_jwt(user));

            userService.save_user(user);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", user.getId());
            ret.addData("userInstance", userODT(user));
            ret.addData("token", user.getJwtToken());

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
                user = new User();
                user.setName(name);
                user.setPassword(UUID.randomUUID().toString());
                user.setEmail(email);
            }

            user.addLinkedAccount(registrationId);

            String appJwt = userService.build_jwt(user);
            user.setJwtToken(appJwt);

            userService.save_user(user);

            ret.setStatus(Status.SUCCESS);
            ret.addData("registrationId", registrationId);
            ret.addData("userInstance", userODT(user));
            ret.addData("token", appJwt);
            return ResponseEntity.ok(ret);

        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }

}
