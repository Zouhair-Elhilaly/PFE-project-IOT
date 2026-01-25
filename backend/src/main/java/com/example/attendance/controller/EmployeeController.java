package com.example.attendance.controller;

import com.example.attendance.dto.EmployeeUpsertRequest;
import com.example.attendance.model.Attendance;
import com.example.attendance.model.Employee;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeController(
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Employee> list() {
        return employeeRepository.findAll();
    }

    @GetMapping("/{id}")
    public Employee get(@PathVariable Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@RequestBody EmployeeUpsertRequest req) {
        if (req == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "body is required");
        if (req.employeeCode() == null || req.employeeCode().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "employeeCode is required");
        if (req.email() == null || req.email().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required");
        if (req.password() == null || req.password().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");

        Employee e = new Employee();
        e.setEmployeeCode(req.employeeCode());
        e.setFirstName(req.firstName() == null ? "" : req.firstName());
        e.setLastName(req.lastName() == null ? "" : req.lastName());
        e.setEmail(req.email());
        e.setPasswordHash(passwordEncoder.encode(req.password()));
        e.setRole(req.role() == null ? "EMPLOYEE" : req.role());
        e.setActive(req.active() == null || req.active());
        return employeeRepository.save(e);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id, @RequestBody EmployeeUpsertRequest patch) {
        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

        if (patch.employeeCode() != null) existing.setEmployeeCode(patch.employeeCode());
        if (patch.firstName() != null) existing.setFirstName(patch.firstName());
        if (patch.lastName() != null) existing.setLastName(patch.lastName());
        if (patch.email() != null) existing.setEmail(patch.email());
        if (patch.password() != null && !patch.password().isBlank()) existing.setPasswordHash(passwordEncoder.encode(patch.password()));
        if (patch.role() != null) existing.setRole(patch.role());
        if (patch.active() != null) existing.setActive(patch.active());

        return employeeRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        employeeRepository.deleteById(id);
    }

    @GetMapping("/{id}/attendance")
    public List<Attendance> attendanceHistory(@PathVariable Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return attendanceRepository.findByEmployeeId(id);
    }
}

