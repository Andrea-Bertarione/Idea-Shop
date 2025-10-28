package com.tweb.ideashop.persistance.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "\"ConfirmationEmail\"")
public class ConfirmationEmail {
    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ConfirmationEmail() { }

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public User getUser() {return user;}
    public void setUser(User user) {this.user = user;}
}
