package com.project.bedmaster.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.bedmaster.dto.UserRequest;
import com.project.bedmaster.dto.UserResponse;
import com.project.bedmaster.entity.User;
import com.project.bedmaster.service.UserService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    public UserService userService;

    @GetMapping("/getUsers")
    public List<User> getUsers() {
        return userService.getUser();
    }

    @GetMapping("/getUsers/id")
    public User getUsers(@PathVariable Integer id) {
        return userService.getUser(id);
    }

    @PostMapping("/createUsers")
    public UserResponse createUsers(@RequestBody UserRequest request) {
        return userService.signup(request);
    }

    @PostMapping("/updateUsers/{id}")
    public UserResponse updateUsers(@PathVariable Integer id, @RequestBody UserRequest request) {
        return userService.updateUsers(id, request);
    }

    @PostMapping("/deleteUsers/{id}")
    public String deleteUsers(@PathVariable Integer id) {
        return userService.deleteUsers(id);
    }

}
