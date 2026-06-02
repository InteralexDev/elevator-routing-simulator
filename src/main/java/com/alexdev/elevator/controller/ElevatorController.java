package com.alexdev.elevator.controller;

import com.alexdev.elevator.dto.*;
import com.alexdev.elevator.model.CabinCall;
import com.alexdev.elevator.model.Elevator;
import com.alexdev.elevator.model.HallCall;
import com.alexdev.elevator.service.ElevatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elevator")
public class ElevatorController {

    private final ElevatorService elevatorService;

    public ElevatorController(ElevatorService elevatorService) {
        this.elevatorService = elevatorService;
    }

    @GetMapping("/status")
    public ElevatorStatusResponse getStatus() {
        Elevator elevator = elevatorService.getElevator();

        return new ElevatorStatusResponse(
                elevator.getCurrentFloor(),
                elevator.getElevatorDirection(),
                elevator.getElevatorState(),
                elevator.isFirefighterMode()
        );
    }

    @PostMapping("/hallcall")
    public ResponseEntity<ApiResponse> hallCall(
            @RequestBody HallCallRequest request) {

        CallResult result = elevatorService.addHallCall(
                new HallCall(
                        request.floor(),
                        request.direction()
                ));

        if (!result.success()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(
                            false,
                            result.message()));
        }

        return ResponseEntity.ok(
                new ApiResponse(
                        true,
                        result.message()));
    }

    @PostMapping("/cabincall")
    public ResponseEntity<ApiResponse> cabinCall(
            @RequestBody CabinCallRequest request) {

        CallResult result = elevatorService.addCabinCall(
                new CabinCall(
                        request.floor()
                ));

        if (!result.success()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(
                            false,
                            result.message()));
        }

        return ResponseEntity.ok(
                new ApiResponse(
                        true,
                        result.message()));
    }

    @PostMapping("/firefighter")
    public ResponseEntity<ApiResponse> firefighter(@RequestBody FirefighterRequest request) {

        boolean activated = elevatorService.activateFirefighterMode(
                request.floor());

        if (!activated) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Invalid floor"));
        }

        return ResponseEntity.ok(
                new ApiResponse(true, "Firefighter mode activated"));
    }

    @PostMapping("/firefighter/disable")
    public ResponseEntity<ApiResponse> disableFirefighterMode() {

        elevatorService.deactivateFirefighterMode();

        return ResponseEntity.ok(
                new ApiResponse(
                        true,
                        "Firefighter mode deactivated"));
    }
}
