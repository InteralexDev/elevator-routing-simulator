package com.alexdev.elevator.controller;

import com.alexdev.elevator.service.ElevatorRenderer;
import com.alexdev.elevator.service.ElevatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class ElevatorViewController {

    private final ElevatorService elevatorService;
    private final ElevatorRenderer elevatorRenderer;

    @GetMapping("/")
    public String elevator(Model model) {
        var elevator = elevatorService.getElevator();

        model.addAttribute("elevator", elevator);
        model.addAttribute("ascii", elevatorRenderer.render(elevator));

        return "elevator";
    }
}