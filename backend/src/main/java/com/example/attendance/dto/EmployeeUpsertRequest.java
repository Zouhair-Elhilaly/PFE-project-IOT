package com.example.attendance.dto;

public record EmployeeUpsertRequest(
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String password,
        String role,
        Boolean active
) {}

