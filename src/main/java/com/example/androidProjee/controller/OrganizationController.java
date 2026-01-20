package com.example.androidProjee.controller;

import com.example.androidProjee.repository.OrganizationRepository;
import com.example.androidProjee.service.OrganizationService;
import com.example.androidProjee.service.UserService;
import com.example.androidProjee.entity.Organization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class OrganizationController {
    @Autowired
    private UserService userService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private OrganizationRepository organizationRepository;



    @GetMapping("/allOrganizations")
    public List<?> getAllOrganizations() {
    return organizationRepository.findAll();
    }


    @PostMapping("/createOrganizations")
    public ResponseEntity<?> createOrganizations(@RequestBody Organization organization) {
        Organization createdOrganization = organizationService.createOrganization(organization);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrganization);
    }


    @PostMapping("/peoples")
    public List<?> peoples(@RequestBody Map<String, Integer> requestBody) {
        int id = requestBody.get("id");
        return organizationService.peopleOfOrganization(id);
    }


    @PostMapping("/peopleCount")
    public int peopleCount(@RequestBody Map<String, Integer> requestBody) {
        int id = requestBody.get("id");
        return organizationService.peopleCountOfOrganizationId(id);
    }


}
