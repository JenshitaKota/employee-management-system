package com.ems.dto;

import com.ems.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String fullName;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String department;

    @NotBlank
    private String designation;

    private Role role = Role.EMPLOYEE; // default; only an existing Admin flow should set ADMIN/MANAGER in a real system

    private Long managerId; // optional - which employee this person reports to
}
