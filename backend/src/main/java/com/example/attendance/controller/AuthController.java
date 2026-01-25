package com.example.attendance.controller;

import com.example.attendance.dto.LoginRequest;
import com.example.attendance.dto.LoginResponse;
import com.example.attendance.dto.RegisterRequest;
import com.example.attendance.model.Employee;
import com.example.attendance.repository.EmployeeRepository;
import com.example.attendance.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        if (req == null || req.email() == null || req.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email and password are required");
        }

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );
        if (!auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        Employee employee = employeeRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String token = jwtService.generateToken(employee.getEmail(), Map.of(
                "role", employee.getRole(),
                "employeeId", employee.getId()
        ));
        return new LoginResponse(token, employee);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Employee register(@RequestBody RegisterRequest req) {
        if (req == null || req.email() == null || req.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email and password are required");
        }
        if (employeeRepository.findByEmail(req.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (req.employeeCode() == null || req.employeeCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "employeeCode is required");
        }

        Employee e = new Employee();
        e.setEmployeeCode(req.employeeCode());
        e.setFirstName(req.firstName() == null ? "" : req.firstName());
        e.setLastName(req.lastName() == null ? "" : req.lastName());
        e.setEmail(req.email());
        e.setPasswordHash(passwordEncoder.encode(req.password()));
        e.setRole(req.role() == null ? "EMPLOYEE" : req.role());
        e.setActive(true);
        return employeeRepository.save(e);
    }
}

