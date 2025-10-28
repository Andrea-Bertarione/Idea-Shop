package com.tweb.ideashop.persistance.entity;

import com.tweb.ideashop.enums.UserSubscription;
import com.tweb.ideashop.persistance.PasswordConverter;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import org.hibernate.annotations.Type;

import java.util.ArrayList;
import java.util.List;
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

    @Column(name = "account_active")
    private boolean accountActive;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscription", columnDefinition = "\"UserSubscription\"")
    private UserSubscription subscription = UserSubscription.FREE;

    @Type(ListArrayType.class)
    @Column(name = "linked_accounts", columnDefinition = "text[]")
    private List<String> linkedAccounts = new ArrayList<>();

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

    public boolean isAccountActive() {
        return accountActive;
    }

    public void setAccountActive(boolean accountActive) {
        this.accountActive = accountActive;
    }

    public List<String> getLinkedAccounts() { return linkedAccounts; }
    public void addLinkedAccount(String account) {
        this.linkedAccounts.add(account);
    }
    public void removeLinkedAccount(String account) {
        this.linkedAccounts.remove(account);
    }

    public void  setSubscription(UserSubscription subscription) { this.subscription = subscription; }
    public UserSubscription getSubscription() { return this.subscription; }

    public void setLinkedAccounts(List<String> linked_accounts) {
        this.linkedAccounts = linked_accounts;
    }
}
