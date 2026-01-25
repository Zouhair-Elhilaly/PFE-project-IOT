package com.example.attendance.controller;

import com.example.attendance.dto.AttendanceLogRequest;
import com.example.attendance.model.Attendance;
import com.example.attendance.model.Employee;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceController(AttendanceRepository attendanceRepository, EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public List<Attendance> getAttendance(@RequestParam(name = "employeeId", required = false) Long employeeId) {
        if (employeeId == null) {
            return attendanceRepository.findAll();
        }
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    @GetMapping("/{id}")
    public Attendance getById(@PathVariable Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attendance not found"));
    }

    // IoT-friendly endpoint (gateway posts CHECK_IN/CHECK_OUT events)
    @PostMapping("/log")
    public ResponseEntity<Attendance> logAttendance(@RequestBody AttendanceLogRequest req) {
        if (req == null || req.employeeCode() == null || req.employeeCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "employeeCode is required");
        }
        final LocalDateTime eventTime = (req.eventTime() == null) ? LocalDateTime.now() : req.eventTime();
        final LocalDate workDate = eventTime.toLocalDate();

        final Employee employee = employeeRepository.findByEmployeeCode(req.employeeCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employee.getId(), workDate)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setEmployee(employee);
                    a.setWorkDate(workDate);
                    a.setStatus("PRESENT");
                    return a;
                });

        // Update traceability fields whenever provided
        if (req.siteId() != null) attendance.setSiteId(req.siteId());
        if (req.siteName() != null) attendance.setSiteName(req.siteName());
        if (req.deviceId() != null) attendance.setDeviceId(req.deviceId());

        final String type = (req.type() == null) ? "CHECK_IN" : req.type().trim().toUpperCase();
        switch (type) {
            case "CHECK_IN" -> {
                if (attendance.getCheckIn() == null) {
                    attendance.setCheckIn(eventTime);
                }
            }
            case "CHECK_OUT" -> attendance.setCheckOut(eventTime);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type must be CHECK_IN or CHECK_OUT");
        }

        Attendance saved = attendanceRepository.save(attendance);
        return ResponseEntity.ok(saved);
    }
}
