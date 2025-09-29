package com.tweb.ideashop.controllers;

import com.tweb.ideashop.data.User;
import com.tweb.ideashop.data.requests.Login_Request;
import com.tweb.ideashop.data.requests.Register_Request;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.User_Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
            User searchRes = userService.validate_user(req.email, req.password);

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", searchRes.getId());
            ret.addData("userInstance", userService.get_user(searchRes.getId()));
            ret.addData("token", "mocktoken");

            return ResponseEntity.ok(ret);
        }
        catch (Exception e){
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ret);
        }
    }
}
