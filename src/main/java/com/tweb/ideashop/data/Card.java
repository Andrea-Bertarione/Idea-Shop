package com.tweb.ideashop.data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.Arrays;
import java.util.UUID;
import java.util.Vector;

@Entity
public class Card {
    @Id
    private UUID id;
    private String name;
    private String description;
    private Vector<Float> position;
    private int price;
    private UUID creator_id;


    private Card[] nextCards;
    private Card[] exclusiveCards; //List of cards that are going to be removed from the shop when this card is bought

    public Card(UUID id, String name, String description, int price, UUID creatorId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        creator_id = creatorId;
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

    public Vector<Float> getPosition() {
        return position;
    }

    public void setPosition(Vector<Float> position) {
        this.position = position;
    }

    public Card[] getNextCards() {
        return nextCards;
    }

    public void setNextCards(Card[] nextCards) {
        this.nextCards = nextCards;
    }

    public Card[] getExclusiveCards() {
        return exclusiveCards;
    }

    public void setExclusiveCards(Card[] exclusiveCards) {
        this.exclusiveCards = exclusiveCards;
    }

    @Override
    public String toString() {
        return "Card{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", nextCards=" + Arrays.toString(nextCards) +
                ", exclusiveCards=" + Arrays.toString(exclusiveCards) +
                '}';
    }

    public UUID getCreator_id() {
        return creator_id;
    }

    public void setCreator_id(UUID creator_id) {
        this.creator_id = creator_id;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}
