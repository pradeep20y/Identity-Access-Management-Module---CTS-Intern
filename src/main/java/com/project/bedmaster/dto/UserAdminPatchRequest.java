package com.project.bedmaster.dto;

import lombok.Data;

@Data
public class UserAdminPatchRequest {
    private String name;
    private String phone;
    private String role;
    private Boolean enabled;

    // Getters and Setters
}