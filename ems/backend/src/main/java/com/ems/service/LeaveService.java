package com.ems.service;

import com.ems.dto.LeaveRequestDto;
import com.ems.exception.ApiException;
import com.ems.model.*;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public LeaveRequest approve(Long leaveId, User currentUser) {
        LeaveRequest request = findOrThrow(leaveId);
        ensurePending(request);

        Employee reviewer = requireReviewer(request, currentUser);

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

    @Transactional
    public LeaveRequest reject(Long leaveId, User currentUser) {
        LeaveRequest request = findOrThrow(leaveId);
        ensurePending(request);

        Employee reviewer = requireReviewer(request, currentUser);

        request.setStatus(LeaveStatus.REJECTED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(request);
    }

    /** An Admin may review anyone's request, a Manager only their own team's. */
    private Employee requireReviewer(LeaveRequest request, User currentUser) {
        Employee reviewer = currentUser.getEmployee();
        Employee manager = request.getEmployee().getManager();
        boolean isTheirManager = reviewer != null && manager != null
                && manager.getId().equals(reviewer.getId());
        if (reviewer == null || (currentUser.getRole() != Role.ADMIN && !isTheirManager)) {
            throw new ApiException("You can only review your own team's requests", HttpStatus.FORBIDDEN);
        }
        return reviewer;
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
