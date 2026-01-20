package com.example.androidProjee.controller;

import com.example.androidProjee.dto.LoginRequest;
import com.example.androidProjee.dto.UserProfileResponse;
import com.example.androidProjee.entity.User;
import com.example.androidProjee.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> result = userService.loginLogic(loginRequest);

        if (result != null && result.containsKey("token")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Giriş Başarısız: Kullanıcı adı veya şifre hatalı.");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User newUser) {
        return userService.registerUserLogic(newUser);
    }

    @PostMapping("/profile")
    public ResponseEntity<UserProfileResponse> showProfile(@RequestHeader("Authorization") String autheader) {
        UserProfileResponse profile = userService.getUserProfile(autheader);

        if (profile != null) {
            return ResponseEntity.ok(profile);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/allPersonels")
    public ResponseEntity<List<UserProfileResponse>> AllUsers() {
        return ResponseEntity.ok(userService.getAllPersonels());
    }

    @GetMapping("/allPersonelsInMyOrg")
    public ResponseEntity<List<UserProfileResponse>> allPersonelsInMyOrganization(@RequestHeader("Authorization") String autheader) {
        return ResponseEntity.ok(userService.getPersonelsInMyOrg(autheader));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") int userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok().build();
    }
}