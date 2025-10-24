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
    private final Map<UUID, Card> completedCards;
    private final Map<UUID, Card> inProgressCards;
    private final Map<UUID, Card> inShopCards;
    private final Map<UUID, Card> removedCardsBuffer;

    public Project(UUID id, String name, String description, int money, UUID owner_id, Boolean public_project) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.money = money;
        this.owner_id = owner_id;
        this.completedCards = new HashMap<UUID, Card>();
        this.inProgressCards = new HashMap<UUID, Card>();
        this.inShopCards = new HashMap<UUID, Card>();
        this.removedCardsBuffer = new  HashMap<UUID, Card>();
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

    public Card[] getCompletedCards() {
        return completedCards.values().toArray(new Card[0]);
    }

    public Card[] getInProgressCards() {
        return inProgressCards.values().toArray(new Card[0]);
    }

    public Card[] getInShopCards() {
        return inShopCards.values().toArray(new Card[0]);
    }

    public void completeCard(Card card) {
        if (this.inProgressCards.get(card.getId()) == null) {
            throw new RuntimeException("completeCard(" + card.toString() + "): Card not found");
        }

        this.inProgressCards.remove(card.getId());
        this.completedCards.put(card.getId(), card);

        for (int i = 0; i < card.getNextCards().length; i++) {
            this.inShopCards.put(card.getNextCards()[i].getId(), card.getNextCards()[i]);
        }
    }

    public void buyCard(Card card) {
        if (this.completedCards.get(card.getId()) == null) {
            throw new RuntimeException("buyCard(" + card.toString() + "): Card not found");
        }

        this.inShopCards.remove(card.getId());

        for (int i = 0; i < card.getExclusiveCards().length; i++) {
            if (this.inShopCards.get(card.getExclusiveCards()[i].getId()) == null) { continue; }

            this.inShopCards.remove(card.getExclusiveCards()[i].getId());
            this.removedCardsBuffer.put(card.getExclusiveCards()[i].getId(), card.getExclusiveCards()[i]);
        }

        this.inProgressCards.put(card.getId(), card);
    }
}
