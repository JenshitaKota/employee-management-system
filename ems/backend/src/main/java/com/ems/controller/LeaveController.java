package com.ems.controller;

import com.ems.dto.LeaveRequestDto;
import com.ems.dto.LeaveRequestResponse;
import com.ems.exception.ApiException;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.service.AccessService;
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
    private final AccessService accessService;

    @PostMapping("/apply/{employeeId}")
    public ResponseEntity<LeaveRequestResponse> apply(
            @PathVariable Long employeeId,
            @Valid @RequestBody LeaveRequestDto dto,
            @AuthenticationPrincipal User currentUser) {
        accessService.requireAccessTo(currentUser, employeeId);
        return ResponseEntity.ok(LeaveRequestResponse.fromEntity(leaveService.apply(employeeId, dto)));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveRequestResponse>> getForEmployee(
            @PathVariable Long employeeId,
            @AuthenticationPrincipal User currentUser) {
        accessService.requireAccessTo(currentUser, employeeId);
        return ResponseEntity.ok(leaveService.getForEmployee(employeeId).stream().map(LeaveRequestResponse::fromEntity).toList());
    }

    // Manager's dashboard: pending requests from their direct reports only.
    // SecurityConfig restricts this URL to MANAGER/ADMIN; a Manager may only ask for
    // their own team, an Admin may ask for any.
    @GetMapping("/manager/{managerId}/pending")
    public ResponseEntity<List<LeaveRequestResponse>> getPendingForManager(
            @PathVariable Long managerId,
            @AuthenticationPrincipal User currentUser) {
        boolean isSelf = currentUser.getEmployee() != null
                && currentUser.getEmployee().getId().equals(managerId);
        if (!isSelf && currentUser.getRole() != Role.ADMIN) {
            throw new ApiException("You can only view your own team's requests", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(leaveService.getPendingForManager(managerId).stream().map(LeaveRequestResponse::fromEntity).toList());
    }

    // Admin-wide view of everything pending, across all managers.
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequestResponse>> getAllPending(@AuthenticationPrincipal User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new ApiException("Only Admins can view all pending requests", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(leaveService.getAllPending().stream().map(LeaveRequestResponse::fromEntity).toList());
    }

    @PutMapping("/{leaveId}/approve")
    public ResponseEntity<LeaveRequestResponse> approve(
            @PathVariable Long leaveId,
            @AuthenticationPrincipal User currentUser) {
        // The reviewer is always the logged-in user, never an id sent by the client.
        return ResponseEntity.ok(LeaveRequestResponse.fromEntity(leaveService.approve(leaveId, currentUser)));
    }

    @PutMapping("/{leaveId}/reject")
    public ResponseEntity<LeaveRequestResponse> reject(
            @PathVariable Long leaveId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(LeaveRequestResponse.fromEntity(leaveService.reject(leaveId, currentUser)));
    }
}
