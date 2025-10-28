package com.tweb.ideashop.persistance.repository;

import com.tweb.ideashop.data.ProjectCardId;
import com.tweb.ideashop.persistance.entity.ProjectCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectCardRepository extends JpaRepository<ProjectCard, ProjectCardId> {
    List<ProjectCard> findByIdProjectId(UUID projectId);
    List<ProjectCard> findByIdCardId(UUID cardId);
}