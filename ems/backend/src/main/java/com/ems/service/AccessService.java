package com.ems.service;

import com.ems.exception.ApiException;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Row-level rule shared by leave and attendance: you can work with your own records,
 *  a Manager also with their direct reports', and an Admin with anyone's. */
@Service
@RequiredArgsConstructor
public class AccessService {

    private final EmployeeRepository employeeRepository;

    public void requireAccessTo(User currentUser, Long employeeId) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        Long ownId = currentUser.getEmployee() != null ? currentUser.getEmployee().getId() : null;
        boolean isSelf = employeeId.equals(ownId);
        boolean isTheirManager = currentUser.getRole() == Role.MANAGER && ownId != null
                && employeeRepository.existsByIdAndManagerId(employeeId, ownId);
        if (!isSelf && !isTheirManager) {
            throw new ApiException("You can only access your own or your team's records", HttpStatus.FORBIDDEN);
        }
    }
}
