package com.tweb.ideashop.controllers;

import com.tweb.ideashop.data.User;
import com.tweb.ideashop.enums.UserSubscription;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.services.User_Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/dev")
public class Dev_Controller {
    private final User_Service userService;

    public Dev_Controller(User_Service userService) {
        this.userService = userService;
    }

    @GetMapping("/setPremium/{id}")
    public String setPremium(@PathVariable String id){
        UUID uuid = UUID.fromString(id);
        User user = this.userService.get_user(uuid);

        user.setSubscription(UserSubscription.PREMIUM);

        return "success, " + user.getName() + " is now Premium";
    }
}
