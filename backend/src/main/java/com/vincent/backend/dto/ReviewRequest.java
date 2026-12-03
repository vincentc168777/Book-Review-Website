package com.vincent.backend.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(
        @NotBlank(message = "userId is required") String userId,   // temporary until login exists
        @Min(value = 1, message = "rating must be at least 1")
        @Max(value = 5, message = "rating must be at most 5") int rating,
        @Size(max = 2000, message = "review must be 2000 characters or less") String body) {}