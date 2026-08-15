package com.ems.controller;

import com.ems.exception.ApiException;
import com.ems.model.Attendance;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/{employeeId}/check-in")
    public ResponseEntity<Attendance> checkIn(@PathVariable Long employeeId, @AuthenticationPrincipal User currentUser) {
        requireSelfOrElevated(currentUser, employeeId);
        return ResponseEntity.ok(attendanceService.checkIn(employeeId));
    }

    @PostMapping("/{employeeId}/check-out")
    public ResponseEntity<Attendance> checkOut(@PathVariable Long employeeId, @AuthenticationPrincipal User currentUser) {
        requireSelfOrElevated(currentUser, employeeId);
        return ResponseEntity.ok(attendanceService.checkOut(employeeId));
    }

    @GetMapping("/{employeeId}/history")
    public ResponseEntity<List<Attendance>> history(@PathVariable Long employeeId, @AuthenticationPrincipal User currentUser) {
        requireSelfOrElevated(currentUser, employeeId);
        return ResponseEntity.ok(attendanceService.getHistory(employeeId));
    }

    // Admin/Manager view: everyone's attendance for a given day (defaults to today)
    @GetMapping("/date")
    public ResponseEntity<List<Attendance>> forDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal User currentUser) {
        if (currentUser.getRole() == Role.EMPLOYEE) {
            throw new ApiException("Not authorized to view company-wide attendance", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(attendanceService.getForDate(date != null ? date : LocalDate.now()));
    }

    private void requireSelfOrElevated(User currentUser, Long targetEmployeeId) {
        boolean isSelf = currentUser.getEmployee() != null
                && currentUser.getEmployee().getId().equals(targetEmployeeId);
        boolean isElevated = currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER;

        if (!isSelf && !isElevated) {
            throw new ApiException("You can only access your own attendance records", HttpStatus.FORBIDDEN);
        }
    }
}
