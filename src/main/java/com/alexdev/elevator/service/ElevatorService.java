package com.alexdev.elevator.service;

import com.alexdev.elevator.config.ElevatorProperties;
import com.alexdev.elevator.dto.ApiResponse;
import com.alexdev.elevator.dto.CallResult;
import com.alexdev.elevator.model.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.stream.Stream;

@Service
@Getter
@Setter
@Slf4j
public class ElevatorService {

    private final Elevator elevator;
    private final ElevatorRenderer elevatorRenderer;
    private final ElevatorProperties elevatorProperties;

    public ElevatorService(ElevatorRenderer elevatorRenderer, ElevatorProperties elevatorProperties) {
        this.elevatorRenderer = elevatorRenderer;
        this.elevatorProperties = elevatorProperties;
        this.elevator = new Elevator();
        System.out.println(elevatorRenderer.render(elevator));
    }

    private boolean isFloorInRange(int floor) {
        return floor >= elevatorProperties.getMinFloor()
                && floor <= elevatorProperties.getMaxFloor();
    }

    private boolean isHallCallValid(HallCall hallCall) {
        int floor = hallCall.getFloor();

        if (!isFloorInRange(floor)) {
            return false;
        }

        if (floor == elevatorProperties.getMinFloor()
                && hallCall.getDirection() == ElevatorDirection.DOWN) {
            return false;
        }

        if (floor == elevatorProperties.getMaxFloor()
                && hallCall.getDirection() == ElevatorDirection.UP) {
            return false;
        }

        return true;
    }

    public CallResult addHallCall(HallCall hallCall) {
        log.info("Hall call request received - floor={} direction={}",
                hallCall.getFloor(),
                hallCall.getDirection());

        if (elevator.isFirefighterMode()) {
            log.warn("Hall call refused - firefighter mode enabled");
            return new CallResult(false, "Firefighter mode is activated, Calls are temporarily disabled.");
        }

        if (!isHallCallValid(hallCall)) {
            log.warn("Hall call refused - floor={} direction={}",
                    hallCall.getFloor(),
                    hallCall.getDirection());
            return new CallResult(false, "This Hall call is not valid!");
        }

        if (hallCall.getDirection() == ElevatorDirection.UP) {
            elevator.getUpStops().add(hallCall);
        } else {
            elevator.getDownStops().add(hallCall);
        }

        log.info("Hall call added successfully - floor={} direction={}",
                hallCall.getFloor(),
                hallCall.getDirection());

        return new CallResult(true, "Hall call accepted");
    }

    public CallResult addCabinCall(CabinCall cabinCall) {
        log.info("Cabin call request received - floor={}", cabinCall.getFloor());

        if (elevator.isFirefighterMode()) {
            log.warn("Cabin call refused - firefighter mode enabled");
            return new CallResult(false, "Firefighter mode is activated, Calls are temporarily disabled.");
        }

        if (!isFloorInRange(cabinCall.getFloor())) {
            log.warn("Cabin call refused - invalid floor={}", cabinCall.getFloor());
            return new CallResult(false, "This Floor is out of range!");
        }
        elevator.getCabinCalls().add(cabinCall.getFloor());

        log.info("Cabin call added successfully - floor={}", cabinCall.getFloor());
        return new CallResult(true, "Cabin call accepted");
    }

    public boolean activateFirefighterMode(int floor) {
        if (!isFloorInRange(floor)) {
            log.warn("Firefighter request refused - invalid floor={}", floor);
            return false;
        }

        elevator.setFirefighterMode(true);
        elevator.getUpStops().clear();
        elevator.getDownStops().clear();
        elevator.getCabinCalls().clear();

        elevator.getCabinCalls().add(floor);

        log.warn("Firefighter mode activated - target floor={}", floor);

        return true;
    }

    public void deactivateFirefighterMode() {
        log.warn("Firefighter mode deactivated");

        this.elevator.setFirefighterMode(false);
    }

    private void standby() {
        log.info("Elevator Stopped - Current floor={}", elevator.getCurrentFloor());

        this.elevator.setElevatorDirection(ElevatorDirection.IDLE);
        this.elevator.setElevatorState(ElevatorState.IDLE);
    }

    private void moveUp() {
        log.info("Elevator going up - Current floor={}", elevator.getCurrentFloor());

        elevator.setCurrentFloor(elevator.getCurrentFloor() + 1);
    }

    private void moveDown() {
        log.info("Elevator going down - Current floor={}", elevator.getCurrentFloor());

        elevator.setCurrentFloor(elevator.getCurrentFloor() - 1);
    }

    private void openDoors() {
        log.info("Elevator doors opened - Seconds={} Current floor={}", this.elevatorProperties.getDoorOpenDuration(), this.elevator.getCurrentFloor());

        this.elevator.setElevatorState(ElevatorState.DOOR_OPEN);
        elevator.setDoorOpenTicks(elevatorProperties.getDoorOpenDuration());
    }

    private int findClosestFloorAcrossAllStops() {
        return Stream.concat(
                        Stream.concat(
                                elevator.getUpStops().stream().map(HallCall::getFloor),
                                elevator.getDownStops().stream().map(HallCall::getFloor)
                        ),
                        elevator.getCabinCalls().stream()
                )
                .min(Comparator.comparingInt(
                        floor -> Math.abs(floor - elevator.getCurrentFloor())))
                .orElseThrow();
    }

    private void handleIdle() {
        int targetFloor = findClosestFloorAcrossAllStops();

        if (targetFloor > elevator.getCurrentFloor()) {
            elevator.setElevatorDirection(ElevatorDirection.UP);
        } else if (targetFloor < elevator.getCurrentFloor()) {
            elevator.setElevatorDirection(ElevatorDirection.DOWN);
        } else {
            elevator.removeCurrentUpStop();
            elevator.removeCurrentDownStop();
            openDoors();
        }
    }

    private void handleUp() {
        this.elevator.setElevatorState(ElevatorState.MOVING);

        if (this.elevator.hasCurrentUpStop() || elevator.hasCurrentCabinCall()) {
            log.info("Removed up Floor - Removed floor={}", elevator.getCurrentFloor());

            this.elevator.removeCurrentUpStop();
            this.elevator.removeCurrentCabinCall();
            openDoors();
            return;
        }

        if (!this.elevator.hasUpStopAbove() && !this.elevator.hasDownStopAbove() && !this.elevator.hasCabinCallAbove()) {
            standby();
        } else {
            moveUp();
        }
    }

    private void handleDown() {
        this.elevator.setElevatorState(ElevatorState.MOVING);

        if (this.elevator.hasCurrentDownStop() || elevator.hasCurrentCabinCall()) {
            log.info("Removed down Floor - Removed floor={}", elevator.getCurrentFloor());

            this.elevator.removeCurrentDownStop();
            this.elevator.removeCurrentCabinCall();
            openDoors();
            return;
        }

        if (!this.elevator.hasDownStopBelow() && !this.elevator.hasUpStopBelow() && !this.elevator.hasCabinCallBelow()) {
            standby();
        } else {
            moveDown();
        }
    }

    @Scheduled(fixedRate = 1000)
    public void runElevator() {
        if (elevator.getElevatorState() == ElevatorState.DOOR_OPEN) {
            elevator.setDoorOpenTicks(
                    elevator.getDoorOpenTicks() - 1);
            if (elevator.getDoorOpenTicks() <= 0) {
                elevator.setElevatorState(ElevatorState.IDLE);
            }
            log.info("Elevator doors still opened - Seconds remaining={} Current floor={}", elevator.getDoorOpenTicks(), elevator.getCurrentFloor());
            return;
        }

        if (this.elevator.hasNoStops()) {
            elevator.setElevatorDirection(ElevatorDirection.IDLE);
            return;
        }

        switch (elevator.getElevatorDirection()) {
            case IDLE -> handleIdle();
            case UP -> handleUp();
            case DOWN -> handleDown();
        }

    }

}
