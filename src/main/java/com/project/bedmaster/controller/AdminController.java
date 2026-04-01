package com.project.bedmaster.controller;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.project.bedmaster.dto.UserAdminPatchRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.project.bedmaster.dto.UserRequest;
import com.project.bedmaster.dto.UserResponse;
import com.project.bedmaster.entity.User;
import com.project.bedmaster.service.UserService;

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

    @PatchMapping("/updateUserRole/{email}")
    public ResponseEntity<?> patchUserByAdmin(
            @PathVariable String email,
            @RequestBody UserAdminPatchRequest patchRequest) throws JsonMappingException {
        System.out.println("admin update patch");
        UserResponse updated = userService.applyAdminPatch(email, patchRequest);
        return ResponseEntity.ok(updated);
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
