package com.alexdev.elevator.dto;

public record ApiResponse(
        boolean success,
        String message
) {
}
