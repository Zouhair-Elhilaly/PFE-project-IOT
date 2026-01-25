package com.example.attendance.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(
        name = "attendance",
        indexes = {
                @Index(name = "idx_attendance_employee_date", columnList = "employee_id,workDate"),
                @Index(name = "idx_attendance_site", columnList = "siteId"),
                @Index(name = "idx_attendance_device", columnList = "deviceId")
        }
)
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    @Column(nullable = false)
    private LocalDate workDate;

    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    private String status; // PRESENT, LATE, ABSENT

    // Multi-site + device traceability
    private String siteId;
    private String siteName;
    private String deviceId; // IoT Device ID
}
