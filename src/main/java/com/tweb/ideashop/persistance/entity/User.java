package com.tweb.ideashop.persistance.entity;

import com.tweb.ideashop.enums.UserSubscription;
import com.tweb.ideashop.persistance.PasswordConverter;
import io.hypersistence.utils.hibernate.type.array.StringArrayType;
import jakarta.persistence.*;
import org.hibernate.annotations.Type;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Entity
@Table(name = "\"User\"")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    @Convert(converter = PasswordConverter.class)
    private String password;

    @Column(name = "jwt_token")
    private String jwtToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscription", columnDefinition = "\"UserSubscription\"")
    private UserSubscription subscription = UserSubscription.FREE;

    @Column(name = "linked_accounts", columnDefinition = "text[]")
    @Type(StringArrayType.class)
    private String[] linkedAccounts = new String[]{};

    public User() {}

    public UUID getId() { return id; }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public String getJwtToken() { return jwtToken; }
    public void setJwtToken(String jwt_token) { this.jwtToken = jwt_token; }

    public String[] getLinkedAccounts() { return linkedAccounts; }
    public void addLinkedAccount(String account) {
        this.linkedAccounts[this.linkedAccounts.length-1] = account;
    }
    public void removeLinkedAccount(String account) {
        for (int i = this.linkedAccounts.length-1; i >= 0; i--) {
            if (this.linkedAccounts[i].equals(account)) {
                this.linkedAccounts[i] = null;
            }
        }
    }

    public void  setSubscription(UserSubscription subscription) { this.subscription = subscription; }
    public UserSubscription getSubscription() { return this.subscription; }

    public void setLinkedAccounts(String[] linked_accounts) {
        this.linkedAccounts = linked_accounts;
    }
}
