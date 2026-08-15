package com.ems.model;

/**
 * The three roles in the system. Spring Security expects role names
 * prefixed with "ROLE_" when checking authorities, handled in
 * User.getAuthorities() - stored here without the prefix for clarity.
 */
public enum Role {
    ADMIN,      // full access: manage employees, view all data, approve any leave
    MANAGER,    // approves/rejects leave requests for their team, views team attendance
    EMPLOYEE    // applies for leave, checks in/out, views own records only
}
