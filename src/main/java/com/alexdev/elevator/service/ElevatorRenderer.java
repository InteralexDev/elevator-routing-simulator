package com.alexdev.elevator.service;

import com.alexdev.elevator.config.ElevatorProperties;
import com.alexdev.elevator.model.Elevator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ElevatorRenderer {

    private final ElevatorProperties elevatorProperties;

    public String render(Elevator elevator) {

        StringBuilder sb = new StringBuilder();

        for (int floor = elevatorProperties.getMaxFloor();
             floor >= elevatorProperties.getMinFloor();
             floor--) {

            final int currentFloor = floor;

            StringBuilder markers = new StringBuilder();

            if (currentFloor == elevator.getCurrentFloor()) {
                markers.append("[E]");
            }

            if (elevator.getUpStops().stream()
                    .anyMatch(call -> call.getFloor() == currentFloor)) {
                markers.append("[U]");
            }

            if (elevator.getDownStops().stream()
                    .anyMatch(call -> call.getFloor() == currentFloor)) {
                markers.append("[D]");
            }

            if (elevator.getCabinCalls().contains(currentFloor)) {
                markers.append("[C]");
            }

            if (markers.isEmpty()) {
                markers.append("[ ]");
            }

            sb.append(String.format("%3d %s%n", currentFloor, markers));
        }

        return sb.toString();
    }
}