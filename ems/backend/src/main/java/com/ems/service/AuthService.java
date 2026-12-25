package com.ems.service;

import com.ems.dto.AuthResponse;
import com.ems.dto.LoginRequest;
import com.ems.dto.RegisterRequest;
import com.ems.exception.ApiException;
import com.ems.model.Employee;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.UserRepository;
import com.ems.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ApiException("An account with this email already exists", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        // Public sign-up always creates an EMPLOYEE. Only an Admin can grant a higher
        // role afterwards (PUT /api/employees/{id}?role=...).
        user.setRole(Role.EMPLOYEE);
        user = userRepository.save(user);

        Employee employee = new Employee();
        employee.setFullName(req.getFullName());
        employee.setDepartment(req.getDepartment());
        employee.setDesignation(req.getDesignation());
        employee.setDateOfJoining(LocalDate.now());
        employee.setUser(user);

        if (req.getManagerId() != null) {
            Employee manager = employeeRepository.findById(req.getManagerId())
                    .orElseThrow(() -> new ApiException("Manager not found", HttpStatus.BAD_REQUEST));
            employee.setManager(manager);
        }

        employee = employeeRepository.save(employee);

        String token = jwtUtil.generateToken(user);
        return new AuthResponse(token, user.getEmail(), user.getRole().name(), employee.getId(), employee.getFullName());
    }

    public AuthResponse login(LoginRequest req) {
        // Delegates to Spring Security's AuthenticationManager, which uses
        // our DaoAuthenticationProvider (UserDetailsService + PasswordEncoder)
        // configured in SecurityConfig - throws AuthenticationException on bad creds.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        String token = jwtUtil.generateToken(user);
        Employee emp = user.getEmployee();

        return new AuthResponse(token, user.getEmail(), user.getRole().name(),
                emp != null ? emp.getId() : null, emp != null ? emp.getFullName() : null);
    }
}
