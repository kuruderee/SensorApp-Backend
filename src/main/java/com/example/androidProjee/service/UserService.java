package com.example.androidProjee.service;

import com.example.androidProjee.dto.LoginRequest;
import com.example.androidProjee.dto.UserProfileResponse;
import com.example.androidProjee.entity.Organization;
import com.example.androidProjee.entity.User;
import com.example.androidProjee.jwt.JwtUtil;
import com.example.androidProjee.repository.OrganizationRepository;
import com.example.androidProjee.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    @Lazy
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    public UserService(UserRepository userRepository, OrganizationRepository organizationRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    public Map<String, Object> loginLogic(LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(loginRequest.getUsername());

            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword(), userDetails.getAuthorities()));

            SecurityContextHolder.getContext().setAuthentication(authentication);


            String role = userDetails.getAuthorities().iterator().next().getAuthority();
            String token = JwtUtil.generateToken(userDetails.getUsername(), role);

            response.put("token", token);
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResponseEntity<?> registerUserLogic(User newUser) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String requesterUsername = auth.getName();
        User requester = userRepository.findByUsername(requesterUsername);

        if (requester == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Yetkisiz işlem.");
        }

        if (requester.getRole().toString().equals("MANAGER")) {
            if (requester.getKurumId() != newUser.getKurumId()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sadece kendi kurumunuza personel ekleyebilirsiniz!");
            }
        }

        newUser.setPassword(bCryptPasswordEncoder.encode(newUser.getPassword()));
        User savedUser = userRepository.save(newUser);

        return ResponseEntity.ok(savedUser);
    }

    public UserProfileResponse getUserProfile(String token) {
        String actualToken = token.startsWith("Bearer ") ? token.substring(7) : token;
        String username = JwtUtil.extractUsername(actualToken);

        User user = userRepository.findByUsername(username);
        if (user == null) return null;

        Organization organization = organizationRepository.findById(user.getKurumId()).orElse(null);

        UserProfileResponse profile = new UserProfileResponse();
        profile.setName(user.getName());
        profile.setEmail(user.getEmail());
        profile.setLastname(user.getLastname());
        profile.setOrganization_name(organization != null ? organization.getOrganization_name() : "Bilinmeyen");
        profile.setRole(user.getRole().toString());

        return profile;
    }

    public List<UserProfileResponse> getAllPersonels() {
        List<User> userList = userRepository.findAll();
        List<UserProfileResponse> responseList = new ArrayList<>();

        for (User user : userList) {
            mapUserToProfileList(user, responseList);
        }
        return responseList;
    }

    public List<UserProfileResponse> getPersonelsInMyOrg(String token) {
        String actualToken = token.startsWith("Bearer ") ? token.substring(7) : token;
        String username = JwtUtil.extractUsername(actualToken);
        User requestUser = userRepository.findByUsername(username);

        if (requestUser == null) return new ArrayList<>();

        List<User> userList = userRepository.findAll();
        List<UserProfileResponse> responseList = new ArrayList<>();

        for (User user : userList) {
            if (user.getKurumId() == requestUser.getKurumId()) {
                mapUserToProfileList(user, responseList);
            }
        }
        return responseList;
    }

    public void deleteUser(int userId) {
        userRepository.deleteById(userId);
    }

    private void mapUserToProfileList(User user, List<UserProfileResponse> list) {
        Organization organization = organizationRepository.findById(user.getKurumId()).orElse(null);
        UserProfileResponse profile = new UserProfileResponse();
        profile.setUserId(user.getId());
        profile.setName(user.getName());
        profile.setLastname(user.getLastname());
        profile.setEmail(user.getEmail());
        profile.setRole(user.getRole().toString());
        profile.setOrganization_name(organization != null ? organization.getOrganization_name() : "Bilinmeyen");
        list.add(profile);
    }
}

