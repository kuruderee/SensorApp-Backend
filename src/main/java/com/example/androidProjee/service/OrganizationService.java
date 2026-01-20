package com.example.androidProjee.service;

import com.example.androidProjee.repository.OrganizationRepository;
import com.example.androidProjee.repository.UserRepository;
import com.example.androidProjee.entity.Organization;
import com.example.androidProjee.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizationService {
    @Autowired
    private OrganizationRepository organizationRepository;
    @Autowired
    private UserRepository userRepository;


    public List<Organization> getAllOrganizations() {

        return organizationRepository.findAll();
    }
    public Organization getOrganizationById(int id) {

        return organizationRepository.findById(id).orElse(null);
    }

    public Organization createOrganization(Organization organization) {
        return organizationRepository.save(organization);
    }

    public List<?> peopleOfOrganization(int id) {
         List<User> people = userRepository.findByKurumId(id);
        return people;
    }
    public int peopleCountOfOrganizationId(int id) {
        List<User> people = userRepository.findByKurumId(id);
        return people.size();
    }



}
