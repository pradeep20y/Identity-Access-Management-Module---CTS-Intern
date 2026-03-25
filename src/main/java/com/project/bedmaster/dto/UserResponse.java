package com.project.bedmaster.dto;


import com.project.bedmaster.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String name;
    private UserRole role;
    private String phone;
    private String email;

}
