package com.alexdev.elevator.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "elevator")
@Getter
@Setter
public class ElevatorProperties {
    private int minFloor;
    private int maxFloor;
    private int doorOpenDuration;
}
