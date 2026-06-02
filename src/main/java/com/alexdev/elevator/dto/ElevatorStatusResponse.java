package com.alexdev.elevator.dto;

import com.alexdev.elevator.model.ElevatorDirection;
import com.alexdev.elevator.model.ElevatorState;

public record ElevatorStatusResponse(
        int currentFloor,
        ElevatorDirection direction,
        ElevatorState state,
        boolean firefighterMode
) {
}
