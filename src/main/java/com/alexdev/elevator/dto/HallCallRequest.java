package com.alexdev.elevator.dto;

import com.alexdev.elevator.model.ElevatorDirection;

public record HallCallRequest(
        int floor,
        ElevatorDirection direction
) {
}
