package com.example.attendance.dto;

import java.time.LocalDateTime;

public record AttendanceLogRequest(
        String employeeCode,
        String type, // CHECK_IN / CHECK_OUT
        LocalDateTime eventTime,
        String siteId,
        String siteName,
        String deviceId
) {}

