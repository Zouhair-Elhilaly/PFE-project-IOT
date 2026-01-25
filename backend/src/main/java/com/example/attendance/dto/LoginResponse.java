package com.example.attendance.dto;

import com.example.attendance.model.Employee;

public record LoginResponse(String token, Employee employee) {}

