package com.campusbridge.backend.dto;
import jakarta.validation.constraints.*;
public record LoginRequest(@NotBlank @Pattern(regexp="[0-9]{1,30}") String studentId, @NotBlank @Size(max=72) String password) {}
