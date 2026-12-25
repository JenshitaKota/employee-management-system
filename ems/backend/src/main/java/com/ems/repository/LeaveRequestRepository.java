package com.ems.repository;

import com.ems.model.LeaveRequest;
import com.ems.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeId(Long employeeId);
    // Used by a manager's "pending approvals" screen: all pending requests
    // from employees who report to this manager.
    List<LeaveRequest> findByEmployeeManagerIdAndStatus(Long managerId, LeaveStatus status);
    List<LeaveRequest> findByStatus(LeaveStatus status);
    List<LeaveRequest> findByReviewedById(Long reviewerId);
    void deleteByEmployeeId(Long employeeId);
}
