package com.tweb.ideashop.data;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class ProjectCardId implements Serializable {
    private UUID projectId;
    private UUID cardId;

    public ProjectCardId(UUID cardId, UUID projectId) {
        this.cardId = cardId;
        this.projectId = projectId;
    }

    public ProjectCardId() {}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectCardId that = (ProjectCardId) o;
        return Objects.equals(cardId, that.cardId) &&
                Objects.equals(projectId, that.projectId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cardId, projectId);
    }

    public UUID getCardId() { return cardId; }
    public void setCardId(UUID cardId) { this.cardId = cardId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
}
