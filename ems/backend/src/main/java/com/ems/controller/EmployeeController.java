package com.ems.controller;

import com.ems.dto.EmployeeDto;
import com.ems.model.Role;
import com.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Fine-grained authorization here builds on top of the coarse rules in
 * SecurityConfig: SecurityConfig already blocks non-Admins from POST/PUT/DELETE
 * and non-Admin/Manager from GET at the URL level. This controller stays
 * simple because that heavy lifting is centralized in one place.
 */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> getAll() {
        return ResponseEntity.ok(employeeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }

    @GetMapping("/manager/{managerId}/team")
    public ResponseEntity<List<EmployeeDto>> getTeam(@PathVariable Long managerId) {
        return ResponseEntity.ok(employeeService.getTeam(managerId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDto> update(
            @PathVariable Long id,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String designation,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Long managerId) {
        return ResponseEntity.ok(employeeService.update(id, department, designation, role, managerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
