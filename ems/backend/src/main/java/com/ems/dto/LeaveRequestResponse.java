package com.ems.dto;

import com.ems.model.LeaveRequest;
import com.ems.model.LeaveStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** What the API returns for a leave request. Never the entity itself: that would expose
 *  the employee's user account, password hash included, and loop between the two. */
public record LeaveRequestResponse(
        Long id,
        PersonRef employee,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        LeaveStatus status,
        PersonRef reviewedBy,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) {
    public static LeaveRequestResponse fromEntity(LeaveRequest r) {
        return new LeaveRequestResponse(
                r.getId(),
                PersonRef.fromEntity(r.getEmployee()),
                r.getStartDate(),
                r.getEndDate(),
                r.getReason(),
                r.getStatus(),
                PersonRef.fromEntity(r.getReviewedBy()),
                r.getCreatedAt(),
                r.getReviewedAt()
        );
    }
}
