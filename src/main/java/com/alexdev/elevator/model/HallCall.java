package com.alexdev.elevator.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HallCall implements Comparable<HallCall> {

    private int floor;
    private ElevatorDirection direction;

    @Override
    public int compareTo(HallCall other) {
        return Integer.compare(this.floor, other.floor);
    }
}
