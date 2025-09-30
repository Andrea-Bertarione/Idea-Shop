package com.tweb.ideashop.controllers;

import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import com.tweb.ideashop.data.User;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class User_Controller {
    private final User_Service userService;

    public User_Controller(User_Service userService) {
        this.userService = userService;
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
    public ResponseEntity<Response> getUser(@AuthenticationPrincipal OAuth2User self) {
        try {
            if (self == null) {
                throw new RuntimeException("User not authenticated");
            }
            if (self.getAttribute("id") == null) {
                throw new RuntimeException("User is not logged in");
            }

            User user = userService.get_user((UUID) self.getAttribute("id"));
            String token = userService.build_jwt(user);
            user.setJWToken(token);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("token", user.getJWToken());

            return ResponseEntity.ok(ret);
        }
        catch (Exception e) {
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ret);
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
