package com.tweb.ideashop.controllers;

import com.tweb.ideashop.persistance.entity.User;
import com.tweb.ideashop.data.requests.JWT_Register_Request;
import com.tweb.ideashop.data.requests.Login_Request;
import com.tweb.ideashop.data.requests.Register_Request;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.ConfirmationEmail_Service;
import com.tweb.ideashop.services.User_Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class Auth_Controller {
    private final User_Service userService;
    private final ConfirmationEmail_Service confirmationEmailService;
    private final JWT_Verifier jwtVerifier;

    public Auth_Controller(User_Service userService, ConfirmationEmail_Service confirmationEmailService,  JWT_Verifier jwtVerifier) {
        this.userService = userService;
        this.confirmationEmailService = confirmationEmailService;
        this.jwtVerifier = jwtVerifier;
    }

    @PostMapping("/register")
    public ResponseEntity<Response> register(@RequestBody Register_Request req){
        try {
            User user = new User();
            user.setName(req.name);
            user.setEmail(req.email);
            user.setPassword(req.password);
            user.setAccountActive(false);

            User alreadyExistingUser = null;
            try {
                alreadyExistingUser = userService.get_user(req.email);
            }
            catch (Exception ignored) {}

            try {
                if (alreadyExistingUser != null && !alreadyExistingUser.isAccountActive() && confirmationEmailService.getConfirmationEmail(alreadyExistingUser).isEmpty()) {
                    alreadyExistingUser.setPassword(req.password);
                    alreadyExistingUser.setName(req.name);
                    userService.save_user(alreadyExistingUser);
                    confirmationEmailService.sendConfirmationEmail(alreadyExistingUser);

                    Response ret = new Response(Status.SUCCESS);
                    ret.addData("id", alreadyExistingUser.getId());
                    ret.addData("userInstance", userService.userODT(alreadyExistingUser));
                    ret.addData("message", "Account already exists, but email was never confirmed, resending");

                    return ResponseEntity.ok(ret);
                }
            }
            catch (Exception e) {
                System.out.println(e.getMessage());
                Response ret = new Response(Status.ERROR);
                ret.addData("userInstance", userService.userODT(alreadyExistingUser));
                ret.addData("errorMessage",  e.getMessage());

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ret);
            }

            userService.save_user(user);
            confirmationEmailService.sendConfirmationEmail(user);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", user.getId());
            ret.addData("userInstance", userService.userODT(user));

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

            if (!user.isAccountActive()) {
                throw new RuntimeException("Please activate your account, an email has been sent already");
            }

            user.setJwtToken(userService.build_jwt(user));

            userService.save_user(user);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", user.getId());
            ret.addData("userInstance", userService.userODT(user));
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

            if (!user.getLinkedAccounts().contains(registrationId)) {
                user.addLinkedAccount(registrationId);
            }

            String appJwt = userService.build_jwt(user);
            user.setJwtToken(appJwt);
            user.setAccountActive(true);

            userService.save_user(user);

            ret.setStatus(Status.SUCCESS);
            ret.addData("registrationId", registrationId);
            ret.addData("userInstance", userService.userODT(user));
            ret.addData("token", appJwt);
            return ResponseEntity.ok(ret);

        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }

    @GetMapping("/confirm/{confirmId}")
    public ResponseEntity<Response> confirm(@PathVariable("confirmId") UUID confirmId){
        try {
            Response ret = new Response(Status.SUCCESS);

            User user = confirmationEmailService.checkConfirmationEmail(confirmId);
            user.setAccountActive(true);

            userService.save_user(user);

            confirmationEmailService.deleteConfirmationEmail(confirmId);

            ret.addData("userInstance", userService.userODT(user));
            return ResponseEntity.ok(ret);
        }
        catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }
}
