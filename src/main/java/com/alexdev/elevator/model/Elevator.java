package com.alexdev.elevator.model;

import lombok.Getter;
import lombok.Setter;

import java.util.TreeSet;

@Getter
@Setter
public class Elevator {

    private int currentFloor;
    private ElevatorDirection elevatorDirection;
    private ElevatorState elevatorState;
    private boolean firefighterMode;

    private TreeSet<HallCall> upStops;
    private TreeSet<HallCall> downStops;

    private TreeSet<Integer> cabinCalls;

    private int doorOpenTicks;

    public Elevator() {
        this.currentFloor = 0;
        this.elevatorDirection = ElevatorDirection.IDLE;
        this.elevatorState = ElevatorState.IDLE;
        this.upStops = new TreeSet<>();
        this.downStops = new TreeSet<>();
        this.cabinCalls = new TreeSet<>();
        this.doorOpenTicks = 0;
        this.firefighterMode = false;
    }

    public boolean hasNoStops() {
        return upStops.isEmpty() && downStops.isEmpty() && cabinCalls.isEmpty();
    }

    public boolean hasCurrentUpStop() {
        return upStops.stream()
                .anyMatch(stop -> stop.getFloor() == currentFloor);
    }

    public boolean hasCurrentDownStop() {
        return downStops.stream()
                .anyMatch(stop -> stop.getFloor() == currentFloor);
    }

    public boolean hasUpStopAbove() {
        return upStops.stream()
                .anyMatch(stop -> stop.getFloor() > currentFloor);
    }

    public boolean hasUpStopBelow() {
        return upStops.stream()
                .anyMatch(stop -> stop.getFloor() < currentFloor);
    }

    public boolean hasDownStopAbove() {
        return downStops.stream()
                .anyMatch(stop -> stop.getFloor() > currentFloor);
    }

    public boolean hasDownStopBelow() {
        return downStops.stream()
                .anyMatch(stop -> stop.getFloor() < currentFloor);
    }

    public void removeCurrentUpStop() {
        upStops.removeIf(stop -> stop.getFloor() == currentFloor);
    }

    public void removeCurrentDownStop() {
        downStops.removeIf(stop -> stop.getFloor() == currentFloor);
    }

    public boolean hasCurrentCabinCall() {
        return cabinCalls.contains(currentFloor);
    }

    public boolean hasCabinCallAbove() {
        return cabinCalls.stream()
                .anyMatch(floor -> floor > currentFloor);
    }

    public boolean hasCabinCallBelow() {
        return cabinCalls.stream()
                .anyMatch(floor -> floor < currentFloor);
    }

    public void removeCurrentCabinCall() {
        cabinCalls.remove(currentFloor);
    }

}
