package com.ems.controller;

import com.ems.dto.LeaveRequestDto;
import com.ems.exception.ApiException;
import com.ems.model.LeaveRequest;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping("/apply/{employeeId}")
    public ResponseEntity<LeaveRequest> apply(
            @PathVariable Long employeeId,
            @Valid @RequestBody LeaveRequestDto dto,
            @AuthenticationPrincipal User currentUser) {
        requireSelfOrElevated(currentUser, employeeId);
        return ResponseEntity.ok(leaveService.apply(employeeId, dto));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveRequest>> getForEmployee(
            @PathVariable Long employeeId,
            @AuthenticationPrincipal User currentUser) {
        requireSelfOrElevated(currentUser, employeeId);
        return ResponseEntity.ok(leaveService.getForEmployee(employeeId));
    }

    // Manager's dashboard: pending requests from their direct reports only.
    // SecurityConfig already restricts this URL to MANAGER/ADMIN.
    @GetMapping("/manager/{managerId}/pending")
    public ResponseEntity<List<LeaveRequest>> getPendingForManager(@PathVariable Long managerId) {
        return ResponseEntity.ok(leaveService.getPendingForManager(managerId));
    }

    // Admin-wide view of everything pending, across all managers.
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequest>> getAllPending(@AuthenticationPrincipal User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new ApiException("Only Admins can view all pending requests", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(leaveService.getAllPending());
    }

    @PutMapping("/{leaveId}/approve")
    public ResponseEntity<LeaveRequest> approve(
            @PathVariable Long leaveId,
            @RequestParam Long reviewerEmployeeId,
            @AuthenticationPrincipal User currentUser) {
        // SecurityConfig already ensures currentUser has role MANAGER/ADMIN
        return ResponseEntity.ok(leaveService.approve(leaveId, reviewerEmployeeId));
    }

    @PutMapping("/{leaveId}/reject")
    public ResponseEntity<LeaveRequest> reject(
            @PathVariable Long leaveId,
            @RequestParam Long reviewerEmployeeId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(leaveService.reject(leaveId, reviewerEmployeeId));
    }

    /** Employees may only touch their own leave data; Managers/Admins may
     *  act on behalf of / view anyone (needed for approvals). This is the
     *  "row-level" RBAC check that URL-level rules in SecurityConfig can't
     *  express, since the employeeId is only known once inside the method. */
    private void requireSelfOrElevated(User currentUser, Long targetEmployeeId) {
        boolean isSelf = currentUser.getEmployee() != null
                && currentUser.getEmployee().getId().equals(targetEmployeeId);
        boolean isElevated = currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER;

        if (!isSelf && !isElevated) {
            throw new ApiException("You can only access your own leave records", HttpStatus.FORBIDDEN);
        }
    }
}
