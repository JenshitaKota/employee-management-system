package com.ems.config;

import com.ems.model.Employee;
import com.ems.model.LeaveRequest;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.LeaveRequestRepository;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Creates a sample manager and employee when EMS_DEMO_PASSWORD is set, so visitors to a
 * hosted copy can sign in without registering. There is no demo Admin on purpose: anyone
 * could then delete everyone else.
 */
@Component
@RequiredArgsConstructor
public class DemoAccounts implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.password}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {
        if (password.isBlank() || userRepository.existsByEmail("manager@ems.demo")) {
            return;
        }
        Employee manager = create("Vikram Shah", "manager@ems.demo", "Engineering Manager", Role.MANAGER, null);
        Employee employee = create("Priya Nair", "employee@ems.demo", "Software Developer", Role.EMPLOYEE, manager);

        LeaveRequest leave = new LeaveRequest();
        leave.setEmployee(employee);
        leave.setStartDate(LocalDate.now().plusDays(12));
        leave.setEndDate(LocalDate.now().plusDays(13));
        leave.setReason("Trip home");
        leaveRequestRepository.save(leave);
    }

    private Employee create(String name, String email, String designation, Role role, Employee manager) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user = userRepository.save(user);

        Employee employee = new Employee();
        employee.setFullName(name);
        employee.setDepartment("Engineering");
        employee.setDesignation(designation);
        employee.setDateOfJoining(LocalDate.now());
        employee.setUser(user);
        employee.setManager(manager);
        return employeeRepository.save(employee);
    }
}
