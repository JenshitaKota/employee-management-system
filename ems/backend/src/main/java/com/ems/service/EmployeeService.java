package com.ems.service;

import com.ems.dto.EmployeeDto;
import com.ems.exception.ApiException;
import com.ems.model.Employee;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public List<EmployeeDto> getAll() {
        return employeeRepository.findAll().stream().map(EmployeeDto::fromEntity).toList();
    }

    public EmployeeDto getById(Long id) {
        return EmployeeDto.fromEntity(findOrThrow(id));
    }

    public List<EmployeeDto> getTeam(Long managerId) {
        return employeeRepository.findByManagerId(managerId).stream().map(EmployeeDto::fromEntity).toList();
    }

    public EmployeeDto update(Long id, String department, String designation) {
        Employee e = findOrThrow(id);
        if (department != null) e.setDepartment(department);
        if (designation != null) e.setDesignation(designation);
        return EmployeeDto.fromEntity(employeeRepository.save(e));
    }

    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ApiException("Employee not found", HttpStatus.NOT_FOUND);
        }
        employeeRepository.deleteById(id);
    }

    private Employee findOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ApiException("Employee not found", HttpStatus.NOT_FOUND));
    }
}
