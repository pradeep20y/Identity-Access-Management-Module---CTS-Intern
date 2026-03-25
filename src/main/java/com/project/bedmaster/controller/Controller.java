package com.project.bedmaster.controller;

import com.project.bedmaster.annotation.AuditSignIn;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.project.bedmaster.dto.LoginResponse;
import com.project.bedmaster.dto.UserRequest;
import com.project.bedmaster.dto.UserResponse;
import com.project.bedmaster.jwt.JwtUtils;
import com.project.bedmaster.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class Controller {

    @Autowired
    public UserService userService;

    @GetMapping("ping")
    public String ping() {
        return "pong";
    }

    @PostMapping("/signup")
    public UserResponse signup(@RequestBody UserRequest userRequest) {
        return userService.signup(userRequest);
    }

    @PostMapping("/signin")
    @AuditSignIn
    public ResponseEntity<?> authenticateUser(@RequestBody UserRequest loginRequest) {
        LoginResponse response = userService.authenticate(loginRequest);
        return ResponseEntity.ok(response);
    }

}