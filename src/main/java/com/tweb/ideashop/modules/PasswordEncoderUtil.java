package com.tweb.ideashop.modules;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordEncoderUtil {
    public static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

    public static boolean checkPassword(String password, String passwordEncoded) {
        return ENCODER.matches(password, passwordEncoded);
    }
}