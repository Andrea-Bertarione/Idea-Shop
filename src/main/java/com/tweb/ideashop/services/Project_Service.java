package com.tweb.ideashop.services;

import com.tweb.ideashop.persistance.entity.Project;
import com.tweb.ideashop.persistance.entity.User;
import com.tweb.ideashop.persistance.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class Project_Service {
    private ProjectRepository projectRepository;

    @Autowired
    public void setProjectRepository(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public ArrayList<Project> getUserProjects(UUID userId) {
        List<Project> projects = projectRepository.findByOwnerId(userId);

        return new ArrayList<>(projects);
    }

    public Project getUserProject(UUID projectId){
        Optional<Project> queryResult = projectRepository.findById(projectId);

        if (queryResult.isEmpty()){ throw new RuntimeException("getUserProject(): Project not found"); }

        return queryResult.get();
    }
}
