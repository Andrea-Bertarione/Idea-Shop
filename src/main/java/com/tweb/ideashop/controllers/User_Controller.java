package com.tweb.ideashop.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tweb.ideashop.data.User;


@RestController
@RequestMapping("/users")
public class User_Controller {
    private final User[] userList = new User[20];

    public User_Controller() {
        for (int i = 0; i < 10; i++) {
            userList[i] = new User("test" + i, "test@gmail.com", "admin");
        }
    }

    @GetMapping("/")
    public User[] getAllUsers(@PathVariable int id) {
        try {
            return this.userList;
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable int id) {
        try {
            // Get data from database
            if (id <= userList.length){
                return this.userList[id];
            }

            throw new Exception("No user found");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PutMapping("/new")
    public void addUser(@PathVariable int id, @RequestBody String entity) {
        try {
            userList[userList.length] = new User("TestCreation", "TestCreation@gmail.com", "admin");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
}
