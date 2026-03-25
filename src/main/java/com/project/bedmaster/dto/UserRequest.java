package com.project.bedmaster.dto;


import com.project.bedmaster.entity.UserRole;
import lombok.Data;

@Data
public class UserRequest {
    private String name;

    private String email;

    private String phone;

    private String password;

    private UserRole role;
}
