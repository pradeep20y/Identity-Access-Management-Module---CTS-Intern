package com.project.bedmaster.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.project.bedmaster.entity.UserRole;
import lombok.Data;

@Data
public class UserRequest {
    private String name;

    private String email;

    private String phone;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private UserRole role;
}
