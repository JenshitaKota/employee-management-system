package com.ems.controller;

import com.ems.dto.AttendanceResponse;
import com.ems.exception.ApiException;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.service.AccessService;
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
    private final AccessService accessService;

    @PostMapping("/{employeeId}/check-in")
    public ResponseEntity<AttendanceResponse> checkIn(@PathVariable Long employeeId, @AuthenticationPrincipal User currentUser) {
        accessService.requireAccessTo(currentUser, employeeId);
        return ResponseEntity.ok(AttendanceResponse.fromEntity(attendanceService.checkIn(employeeId)));
    }

    @PostMapping("/{employeeId}/check-out")
    public ResponseEntity<AttendanceResponse> checkOut(@PathVariable Long employeeId, @AuthenticationPrincipal User currentUser) {
        accessService.requireAccessTo(currentUser, employeeId);
        return ResponseEntity.ok(AttendanceResponse.fromEntity(attendanceService.checkOut(employeeId)));
    }

    @GetMapping("/{employeeId}/history")
    public ResponseEntity<List<AttendanceResponse>> history(@PathVariable Long employeeId, @AuthenticationPrincipal User currentUser) {
        accessService.requireAccessTo(currentUser, employeeId);
        return ResponseEntity.ok(attendanceService.getHistory(employeeId).stream().map(AttendanceResponse::fromEntity).toList());
    }

    // Admin/Manager view: everyone's attendance for a given day (defaults to today)
    @GetMapping("/date")
    public ResponseEntity<List<AttendanceResponse>> forDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal User currentUser) {
        if (currentUser.getRole() == Role.EMPLOYEE) {
            throw new ApiException("Not authorized to view company-wide attendance", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(attendanceService.getForDate(date != null ? date : LocalDate.now())
                .stream().map(AttendanceResponse::fromEntity).toList());
    }
}
