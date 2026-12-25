package com.ems.dto;

import com.ems.model.Attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** What the API returns for one day of attendance. */
public record AttendanceResponse(
        Long id,
        PersonRef employee,
        LocalDate date,
        LocalDateTime checkInTime,
        LocalDateTime checkOutTime
) {
    public static AttendanceResponse fromEntity(Attendance a) {
        return new AttendanceResponse(
                a.getId(),
                PersonRef.fromEntity(a.getEmployee()),
                a.getDate(),
                a.getCheckInTime(),
                a.getCheckOutTime()
        );
    }
}
