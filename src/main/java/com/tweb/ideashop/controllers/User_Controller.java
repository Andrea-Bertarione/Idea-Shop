package com.tweb.ideashop.controllers;

import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.Response;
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
    private int index = 0;

    public User_Controller() {
        for (int i = 0; i < 10; i++) {
            userList[i] = new User("test" + i, "test@gmail.com", "admin");
        }
    }

    @GetMapping("/")
    public User[] getAllUsers() {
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
            if (id <= userList.length && userList[id] != null) {
                return this.userList[id];
            }

            throw new Exception("No user found");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PutMapping("/new")
    public Response addUser(@RequestBody String entity) {
        try {
            int id = index;
            userList[id] = new User("TestCreation", "TestCreation@gmail.com", "admin");
            index++;

            Response ret = new Response(Status.SUCCESS);
            ret.addData("id", id);
            ret.addData("userInstance", userList[id]);

            return ret;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
}
