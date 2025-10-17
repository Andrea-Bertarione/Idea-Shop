package com.tweb.ideashop.controllers;

import com.tweb.ideashop.data.Project;
import com.tweb.ideashop.data.User;
import com.tweb.ideashop.enums.Status;
import com.tweb.ideashop.modules.JWT_Verifier;
import com.tweb.ideashop.modules.Response;
import com.tweb.ideashop.services.Project_Service;
import com.tweb.ideashop.services.User_Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/projects")
public class Project_Controller {
    private final Project_Service project_Service;
    private final User_Service user_Service;
    private final JWT_Verifier jwtVerifier;

    public Project_Controller(Project_Service project_service, User_Service user_service,  JWT_Verifier jwtVerifier) {
        this.project_Service = project_service;
        this.user_Service = user_service;
        this.jwtVerifier = jwtVerifier;
    }

    //helper functions
    private String getTokenFromHeader(String authHeader){
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }
        return authHeader.substring(7);
    }

    private UUID getUserIDFromToken(String token){
        return UUID.fromString(jwtVerifier.extractClaim( token,
                claims -> claims.get("id", String.class)
        ));
    }

    // Get all projects(shallow copy, with reduced information for faster load) of the user
    @GetMapping("/")
    public ResponseEntity<Response> getProjects(@RequestHeader("Authorization") String authHeader){
        try {
            Response ret = new Response(Status.SUCCESS);
            String Token = getTokenFromHeader(authHeader);
            UUID id = getUserIDFromToken(Token);
            User user = this.user_Service.get_user(id);

            ret.addData("projects", this.project_Service.getUserProjectsShallow(user));

            return ResponseEntity.ok(ret);
        }
        catch (Exception e){
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ret);
        }
    }

    //Get specific project data (Requires to be logged, the params are both ids)
    @GetMapping("/{ownerId}/{projectId}")
    public ResponseEntity<Response> getProject(@RequestHeader("Authorization") String authHeader, @PathVariable("ownerId") String ownerId, @PathVariable("projectId") String projectId){
        try {
            Response ret = new Response(Status.SUCCESS);
            /*User owner = this.user_Service.get_user(UUID.fromString(ownerId));
            UUID userId;

            try {
                String Token = getTokenFromHeader(authHeader);
                userId = getUserIDFromToken(Token);
            }
            catch (Exception e){
                userId = null;
            }
            ret.addData("project", this.project_Service.getUserProject(owner, UUID.fromString(projectId), userId));
            */
            ret.addData("ownerName", "Andrea bertarione");
            ret.addData("project", new Project(UUID.randomUUID(), "Example 1", "A project to showcase some of the website's functionalities", 200, UUID.randomUUID(), true));

            return ResponseEntity.ok(ret);
        }
        catch (Exception e){
            Response ret = new Response(Status.ERROR);
            ret.addData("errorMessage", e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ret);
        }
    }
}
