package com.tweb.ideashop.controllers;

import com.tweb.ideashop.data.User;
import com.tweb.ideashop.data.requests.Login_Request;
import com.tweb.ideashop.data.requests.Register_Request;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class Auth_Controller {
    private final User_Service userService;

    public Auth_Controller(User_Service userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Response> register(@RequestBody Register_Request req){
        try {
            UUID id = userService.add_user(req.name, req.email, req.password);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", id);
            ret.addData("userInstance", userService.get_user(id));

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
            user.setJWToken(userService.build_jwt(user));

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", user.getId());
            ret.addData("userInstance", user);
            ret.addData("token", user.getJWToken());

            return ResponseEntity.ok(ret);
        }
        catch (Exception e){
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }

    @GetMapping("/oauth2/{registrationId}")
    public ResponseEntity<Response> oauth2(
            @PathVariable("registrationId") String registrationId,
            @AuthenticationPrincipal OAuth2User self
    ) {
        try {
            UUID userId = userService.add_user(self.getAttribute("name"), UUID.randomUUID().toString(), self.getAttribute("email"));
            User user = userService.get_user(userId);
            user.addLinkedAccount(registrationId);

            user.setJWToken(userService.build_jwt(user));

            Response ret = new Response(Status.SUCCESS);
            ret.addData("registrationId", registrationId);
            ret.addData("userInstance", user);
            ret.addData("token", user.getJWToken());

            return ResponseEntity.ok(ret);
        } catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }
}
