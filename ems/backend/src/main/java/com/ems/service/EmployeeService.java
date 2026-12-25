package com.ems.service;

import com.ems.dto.EmployeeDto;
import com.ems.exception.ApiException;
import com.ems.model.Employee;
import com.ems.model.Role;
import com.ems.repository.AttendanceRepository;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.LeaveRequestRepository;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final AttendanceRepository attendanceRepository;

    public List<EmployeeDto> getAll() {
        return employeeRepository.findAll().stream().map(EmployeeDto::fromEntity).toList();
    }

    public EmployeeDto getById(Long id) {
        return EmployeeDto.fromEntity(findOrThrow(id));
    }

    public List<EmployeeDto> getTeam(Long managerId) {
        return employeeRepository.findByManagerId(managerId).stream().map(EmployeeDto::fromEntity).toList();
    }

    /** Admin-only (see SecurityConfig). This is the only way to change someone's role. */
    @Transactional
    public EmployeeDto update(Long id, String department, String designation, Role role, Long managerId) {
        Employee e = findOrThrow(id);
        if (department != null) e.setDepartment(department);
        if (designation != null) e.setDesignation(designation);
        if (managerId != null) {
            if (managerId.equals(id)) {
                throw new ApiException("An employee cannot be their own manager", HttpStatus.BAD_REQUEST);
            }
            e.setManager(findOrThrow(managerId));
        }
        if (role != null && e.getUser() != null) {
            e.getUser().setRole(role);
            userRepository.save(e.getUser());
        }
        return EmployeeDto.fromEntity(employeeRepository.save(e));
    }

    /** Removes the person, their login, and their leave and attendance records. */
    @Transactional
    public void delete(Long id) {
        Employee e = findOrThrow(id);
        employeeRepository.findByManagerId(id).forEach(member -> member.setManager(null));
        leaveRequestRepository.findByReviewedById(id).forEach(leave -> leave.setReviewedBy(null));
        leaveRequestRepository.deleteByEmployeeId(id);
        attendanceRepository.deleteByEmployeeId(id);
        if (e.getUser() != null) {
            userRepository.delete(e.getUser()); // cascades to the employee
        } else {
            employeeRepository.delete(e);
        }
    }

    private Employee findOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ApiException("Employee not found", HttpStatus.NOT_FOUND));
    }
}
