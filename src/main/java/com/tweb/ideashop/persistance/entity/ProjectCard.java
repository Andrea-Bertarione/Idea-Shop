package com.tweb.ideashop.persistance.entity;

import com.tweb.ideashop.data.ProjectCardId;
import jakarta.persistence.*;

@Entity
@Table(name = "\"ProjectCard\"")
public class ProjectCard {
    @EmbeddedId
    private ProjectCardId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cardId", insertable = false, updatable = false)  // Match the embeddable field name
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projectId", insertable = false, updatable = false)  // Match embeddable field name
    private Project project;

    @Column(name = "position_x")
    private int positionX;

    @Column(name = "position_y")
    private int positionY;

    private String status;

    public ProjectCard() {}

    public ProjectCard(Card card, Project project) {
        this.card = card;
        this.project = project;
        this.id = new ProjectCardId(card.getId(), project.getId());
    }

    // getters and setters
    public ProjectCardId getId() { return id; }
    public void setId(ProjectCardId id) { this.id = id; }

    public Card getCard() { return card; }
    public void setCard(Card card) {
        this.card = card;
        if (id == null) id = new ProjectCardId();
        id.setCardId(card.getId());
    }

    public Project getProject() { return project; }
    public void setProject(Project project) {
        this.project = project;
        if (id == null) id = new ProjectCardId();
        id.setProjectId(project.getId());
    }

    public int getPositionX() { return positionX; }
    public void setPositionX(int positionX) { this.positionX = positionX; }

    public int getPositionY() { return positionY; }
    public void setPositionY(int positionY) { this.positionY = positionY; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
