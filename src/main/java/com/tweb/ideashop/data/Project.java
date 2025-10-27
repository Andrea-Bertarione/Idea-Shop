package com.tweb.ideashop.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Project {
    private UUID id;
    private String name;
    private String description;
    private int money;
    private UUID owner_id;
    private Boolean public_project;
    private final Map<UUID, Card> project_cards;

    public Project(UUID id, String name, String description, int money, UUID owner_id, Boolean public_project) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.money = money;
        this.owner_id = owner_id;
        this.project_cards = new HashMap<UUID, Card>();
        this.public_project = public_project;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public UUID getOwner_id() {
        return owner_id;
    }

    public void setOwner_id(UUID owner_id) {
        this.owner_id = owner_id;
    }

    public Boolean getPublic_project() {
        return public_project;
    }

    public void setPublic_project(Boolean public_project) {
        this.public_project = public_project;
    }

    public void completeCard(Card card) {

    }

    public void buyCard(Card card) {

    }

    public void sellCard(Card card) {

    }

    public void addCard(Card card) {
        this.project_cards.put(card.getId(), card);
    }

    public Map<UUID, Card> getProject_cards() {
        return project_cards;
    }

    public Card getCard(UUID id) {
        return project_cards.get(id);
    }
}
