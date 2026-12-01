package com.campusbridge.backend.dto;
public record ProfileResponse(Long id, String fullName, String studentId,
    String course, Integer yearOfStudy, boolean availableAsBuddy,
    String hobbies, String activities) {}
