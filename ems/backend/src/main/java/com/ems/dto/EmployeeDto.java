package com.ems.dto;

import com.ems.model.Employee;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * We never return the raw Employee/User entity directly from a controller -
 * that would leak the password hash and create infinite-recursion JSON
 * issues (Employee -> User -> Employee -> ...). This flat DTO is the
 * public-facing shape.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDto {
    private Long id;
    private String fullName;
    private String email;
    private String department;
    private String designation;
    private LocalDate dateOfJoining;
    private String role;
    private Long managerId;
    private String managerName;
    private Integer annualLeaveBalance;

    public static EmployeeDto fromEntity(Employee e) {
        return new EmployeeDto(
                e.getId(),
                e.getFullName(),
                e.getUser() != null ? e.getUser().getEmail() : null,
                e.getDepartment(),
                e.getDesignation(),
                e.getDateOfJoining(),
                e.getUser() != null ? e.getUser().getRole().name() : null,
                e.getManager() != null ? e.getManager().getId() : null,
                e.getManager() != null ? e.getManager().getFullName() : null,
                e.getAnnualLeaveBalance()
        );
    }
}
