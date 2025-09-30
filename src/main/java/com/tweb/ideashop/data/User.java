package com.tweb.ideashop.data;

import java.util.UUID;

public class User {
    private UUID id;
    private String name;
    private String email;
    private String password;
    private String JWToken;

    public User(UUID id, String newName, String newEmail, String newPassword) {
        this.id = id;
        this.name = newName;
        this.email = newEmail;
        this.password = newPassword;
    }

    public UUID getId() { return id; }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getJWToken() { return JWToken; }
    public void setJWToken(String JWToken) { this.JWToken = JWToken; }
}
