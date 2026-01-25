package com.example.attendance.dto;

public record RegisterRequest(
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String password,
        String role
) {}

