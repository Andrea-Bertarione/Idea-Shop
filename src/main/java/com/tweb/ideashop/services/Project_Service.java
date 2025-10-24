package com.tweb.ideashop.services;

import com.tweb.ideashop.data.Project;
import com.tweb.ideashop.data.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;

@Service
public class Project_Service {
    public ArrayList<Project> getUserProjectsShallow(User user){
        ArrayList<Project> projects = user.getProjects();
        ArrayList<Project> projectsShallow = new ArrayList<Project>();

        for (Project project : projects){
            Project copy = new Project(project.getId(), project.getName(), project.getDescription(), project.getMoney(), user.getId(), project.getPublic_project());
            projectsShallow.add(copy);
        }

        return projectsShallow;
    }

    public ArrayList<Project> getUserProjectsDeep(User user){
        return user.getProjects();
    }

    public Project getUserProject(User owner, UUID projectId, UUID userId){
        ArrayList<Project> projects = getUserProjectsDeep(owner);

        for (Project project : projects){
            if (project.getId().equals(projectId)){
                if (!project.getPublic_project() && !project.getOwner_id().equals(userId)){
                        throw new RuntimeException("getUserProject(): Project is private");
                }
                return project;
            }
        }

        throw new RuntimeException("getUserProject(): Project not found");
    }
}
