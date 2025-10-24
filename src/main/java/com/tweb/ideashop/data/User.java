package com.tweb.ideashop.data;

import com.tweb.ideashop.enums.UserSubscription;

import java.util.ArrayList;
import java.util.UUID;

public class User {
    private final UUID id;
    private String name;
    private String email;
    private String password;
    private String jwt_token;
    private UserSubscription  subscription = UserSubscription.FREE;
    private final ArrayList<String> linked_accounts;
    private final ArrayList<Project> projects;

    public User(UUID id, String newName, String newEmail, String newPassword) {
        this.id = id;
        this.name = newName;
        this.email = newEmail;
        this.password = newPassword;
        this.projects = new ArrayList<Project>();
        this.linked_accounts = new ArrayList<String>();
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

    public String getJwt_token() { return jwt_token; }
    public void setJwt_token(String jwt_token) { this.jwt_token = jwt_token; }

    public ArrayList<String> getLinked_accounts() { return linked_accounts; }
    public void addLinkedAccount(String account) {
        this.linked_accounts.add(account);
    }
    public void removeLinkedAccount(String account) {
        this.linked_accounts.remove(account);
    }

    public void  setSubscription(UserSubscription subscription) { this.subscription = subscription; }
    public UserSubscription getSubscription() { return this.subscription; }

    public ArrayList<Project> getProjects() { return projects; }
    public void addProject(Project project) { this.projects.add(project); }
    public void removeProject(Project project) { this.projects.remove(project); }
}
