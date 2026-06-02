# Elevator Routing Simulator

## Overview

This project is a simulation of an elevator routing system developed as part of a technical assessment.

The objective is to model the behavior of an elevator capable of receiving requests from both outside and inside the cabin, dynamically adapting its routing while moving.

The simulation is exposed through a REST API and includes a simple web interface displaying the current elevator state.

---

## Technology Stack

* Java 17
* Spring Boot 3.5.x
* Maven
* Spring Web
* Spring Scheduling
* Spring Security
* Thymeleaf
* Lombok

---

## Elevator Features

### Hall Calls

Users can request the elevator from outside the cabin.

Each hall call contains:

* The floor from which the elevator is requested
* The desired direction (UP or DOWN)

Example:

A user located on floor 5 wants to go down:

```json
{
  "floor": 5,
  "direction": "DOWN"
}
```

Rules:

* The DOWN button does not exist on the lowest floor.
* The UP button does not exist on the highest floor.

---

### Cabin Calls

Once inside the elevator, a passenger can select a destination floor.

Example:

```json
{
  "floor": 10
}
```

---

### Routing Strategy

The elevator:

* Knows its current floor
* Knows its current direction (UP, DOWN, IDLE)
* Accepts requests while already moving
* Chooses the closest request when idle
* Continues in its current direction whenever possible
* Stops when reaching a requested floor
* Opens its doors for a configurable amount of time

---

### Firefighter Priority Mode

A firefighter can request exclusive access to the elevator.

When activated:

* All current requests are removed
* New Hall Calls are rejected
* New Cabin Calls are rejected
* The elevator becomes dedicated to the firefighter destination

The mode remains active until manually disabled.

This functionality is protected using Spring Security.

---

## Configuration

### application.properties

Example:

```properties
elevator.min-floor=-10
elevator.max-floor=10
elevator.door-open-seconds=5
```

---

## API Endpoints

---

### Get Elevator Status

Returns the current elevator state.

**Request**

```http
GET /api/elevator/status
```

**Response**

```json
{
  "currentFloor": 5,
  "elevatorDirection": "UP",
  "elevatorState": "MOVING"
}
```

---

### Create Hall Call

Creates a new hall call.

**Request**

```http
POST /api/elevator/hallcall
```

**Body**

```json
{
  "floor": 5,
  "direction": "UP"
}
```

**Success Response**

```json
{
  "success": true,
  "message": "Hall call accepted"
}
```

**Error Response**

```json
{
  "success": false,
  "message": "This Hall call is not valid!"
}
```

---

### Create Cabin Call

Creates a new cabin call.

**Request**

```http
POST /api/elevator/cabincall
```

**Body**

```json
{
  "floor": 10
}
```

**Success Response**

```json
{
  "success": true,
  "message": "Cabin call accepted"
}
```

**Error Response**

```json
{
  "success": false,
  "message": "This Floor is out of range!"
}
```

---

### Activate Firefighter Mode

Requires authentication.

**Request**

```http
POST /api/elevator/firefighter
```

**Authentication**

Basic Authentication

```text
username: firefighter
password: firefighter
```

**Body**

```json
{
  "floor": 0
}
```

**Success Response**

```json
{
  "success": true,
  "message": "Firefighter mode activated"
}
```

---

### Deactivate Firefighter Mode

Requires authentication.

**Request**

```http
POST /api/elevator/firefighter/disable
```

**Authentication**

Basic Authentication

```text
username: firefighter
password: firefighter
```

**Success Response**

```json
{
  "success": true,
  "message": "Firefighter mode deactivated"
}
```

---

## Web Interface

The application provides a Thymeleaf page displaying:

* Current floor
* Current direction
* Pending Hall Calls
* Pending Cabin Calls
* ASCII representation of the building

### Endpoint

```http
GET /
```

---

## ASCII Renderer

Example:

```text
 10 [D]
  9 [ ]
  8 [ ]
  7 [C]
  6 [ ]
  5 [U][D]
  4 [ ]
  3 [ ]
  2 [ ]
  1 [ ]
  0 [E]
 -1 [U]
```

Legend:

* [E] Elevator
* [U] Hall Call UP
* [D] Hall Call DOWN
* [C] Cabin Call

---

## Security

Spring Security is used to protect firefighter operations.

Available user:

```text
Username: firefighter
Password: firefighter
Role: FIREFIGHTER
```

---

## Project Structure

```text
config
controller
dto
model
service
```

Main classes:

```text
Elevator
HallCall
CabinCall
ElevatorService
ElevatorRenderer
ElevatorController
SecurityConfig
```

---

## Possible Improvements

* Multiple elevators
* Maximum passenger capacity
* More advanced dispatching algorithms
* Persistence layer
* Automated unit and integration tests
* Real-time UI updates using WebSockets
* UML documentation

```
```

## Run

```bash
./mvnw spring-boot:run
```
