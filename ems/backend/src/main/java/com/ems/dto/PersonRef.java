package com.ems.dto;

import com.ems.model.Employee;

/** Just enough about a person to show their name next to a record. */
public record PersonRef(Long id, String fullName) {
    public static PersonRef fromEntity(Employee e) {
        return e == null ? null : new PersonRef(e.getId(), e.getFullName());
    }
}
