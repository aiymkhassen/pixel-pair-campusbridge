package com.campusbridge.backend.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(
 @NotBlank @Size(max=150) String fullName,
 @NotBlank @Pattern(regexp="[0-9]{1,30}") String studentId,
 @NotBlank @Size(min=8,max=72) String password,
 @NotBlank @Size(max=150) String course,
 @NotNull @Min(1) @Max(4) Integer yearOfStudy,
 @Size(max=1000) String hobbies,
 @Size(max=1000) String activities
) {}
