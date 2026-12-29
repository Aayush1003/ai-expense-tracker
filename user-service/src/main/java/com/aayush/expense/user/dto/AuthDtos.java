package com.aayush.expense.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @NotBlank String password,
            String householdName,
            String inviteCode,
            String currency
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record UserSummary(
            Long id,
            String fullName,
            String email,
            String role,
            Long householdId,
            String householdName,
            String inviteCode,
            String currency
    ) {}

    public record AuthResponse(
            String token,
            UserSummary user
    ) {}
}
