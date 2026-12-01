package com.campusbridge.backend.dto;
import jakarta.validation.constraints.*;
public record ProfileRequest(
    @NotBlank @Size(max=150) String course,
    @NotNull @Min(1) @Max(4) Integer yearOfStudy,
    Boolean availableAsBuddy,
    @Size(max=1000) String hobbies,
    @Size(max=1000) String activities
) {}
