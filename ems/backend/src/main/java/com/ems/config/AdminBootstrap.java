package com.ems.config;

import com.ems.model.Employee;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Creates the first Admin at startup from EMS_ADMIN_EMAIL and EMS_ADMIN_PASSWORD.
 * Public sign-up can only create Employees, so without this nobody could ever become
 * an Admin. Does nothing if either variable is missing or the account already exists.
 */
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String email;

    @Value("${app.admin.password}")
    private String password;

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank() || userRepository.existsByEmail(email)) {
            return;
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.ADMIN);
        user = userRepository.save(user);

        Employee employee = new Employee();
        employee.setFullName("Administrator");
        employee.setDepartment("Administration");
        employee.setDesignation("Admin");
        employee.setDateOfJoining(LocalDate.now());
        employee.setUser(user);
        employeeRepository.save(employee);
    }
}
