package com.ems.service;

import com.ems.dto.LeaveRequestDto;
import com.ems.exception.ApiException;
import com.ems.model.*;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * The core workflow of the app: an Employee applies, a Manager/Admin
 * approves or rejects, and the employee's leave balance is only ever
 * decremented on approval (never on the initial request) - so a pending
 * or rejected request never costs the employee days.
 */
@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveRequest apply(Long employeeId, LeaveRequestDto dto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ApiException("Employee not found", HttpStatus.NOT_FOUND));

        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new ApiException("End date cannot be before start date", HttpStatus.BAD_REQUEST);
        }

        long requestedDays = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        if (requestedDays > employee.getAnnualLeaveBalance()) {
            throw new ApiException(
                    "Requested " + requestedDays + " days but only " + employee.getAnnualLeaveBalance() + " remaining",
                    HttpStatus.BAD_REQUEST);
        }

        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setStartDate(dto.getStartDate());
        request.setEndDate(dto.getEndDate());
        request.setReason(dto.getReason());
        request.setStatus(LeaveStatus.PENDING);

        return leaveRequestRepository.save(request);
    }

    public List<LeaveRequest> getForEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }

    /** Pending requests for everyone reporting to this manager - what a
     *  manager sees on their approvals dashboard. */
    public List<LeaveRequest> getPendingForManager(Long managerId) {
        return leaveRequestRepository.findByEmployeeManagerIdAndStatus(managerId, LeaveStatus.PENDING);
    }

    public List<LeaveRequest> getAllPending() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
    }

    public LeaveRequest approve(Long leaveId, Long reviewerEmployeeId) {
        LeaveRequest request = findOrThrow(leaveId);
        ensurePending(request);

        Employee reviewer = employeeRepository.findById(reviewerEmployeeId)
                .orElseThrow(() -> new ApiException("Reviewer not found", HttpStatus.NOT_FOUND));

        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        Employee employee = request.getEmployee();

        if (days > employee.getAnnualLeaveBalance()) {
            throw new ApiException("Employee no longer has enough leave balance", HttpStatus.BAD_REQUEST);
        }

        employee.setAnnualLeaveBalance((int) (employee.getAnnualLeaveBalance() - days));
        employeeRepository.save(employee);

        request.setStatus(LeaveStatus.APPROVED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(request);
    }

    public LeaveRequest reject(Long leaveId, Long reviewerEmployeeId) {
        LeaveRequest request = findOrThrow(leaveId);
        ensurePending(request);

        Employee reviewer = employeeRepository.findById(reviewerEmployeeId)
                .orElseThrow(() -> new ApiException("Reviewer not found", HttpStatus.NOT_FOUND));

        request.setStatus(LeaveStatus.REJECTED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(request);
    }

    private void ensurePending(LeaveRequest request) {
        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new ApiException("This request has already been " + request.getStatus(), HttpStatus.BAD_REQUEST);
        }
    }

    private LeaveRequest findOrThrow(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ApiException("Leave request not found", HttpStatus.NOT_FOUND));
    }
}
