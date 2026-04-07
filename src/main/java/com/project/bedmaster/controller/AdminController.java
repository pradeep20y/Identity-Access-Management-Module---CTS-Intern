package com.project.bedmaster.controller;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.project.bedmaster.dto.UserAdminPatchRequest;
import com.project.bedmaster.exception.UserNotFoundException;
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

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/getUsers")
    public List<UserResponse> getUsers() {
        return userService.getUser();
    }

    @GetMapping("/getUsers/{id}")
    public UserResponse getUsers(@PathVariable Long id) throws UserNotFoundException {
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

    @PutMapping("/updateUsers/{id}")
    public UserResponse updateUsers(@PathVariable Long id, @RequestBody UserRequest request) {
        return userService.updateUsers(id, request);
    }

    @DeleteMapping("/deleteUsers/{id}")
    public String deleteUsers(@PathVariable Long id) {
        return userService.deleteUsers(id);
    }

}
