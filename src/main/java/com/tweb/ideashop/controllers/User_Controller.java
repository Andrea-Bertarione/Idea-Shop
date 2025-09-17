package com.tweb.ideashop.controllers;

import org.springframework.web.bind.annotation.*;
import com.tweb.ideashop.data.User;

@RestController
@RequestMapping("/users")
public class User_Controller {

    @GetMapping("/{id}")
    public User getAllDetails(@PathVariable int id) {
        try {
            if (id == 1234){
                return new User("Mario", "Mario@test.com", "test");
            }

            throw new Exception("No user found");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
