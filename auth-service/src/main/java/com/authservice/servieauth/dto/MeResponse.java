package com.authservice.servieauth.dto;

import com.authservice.servieauth.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MeResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
}