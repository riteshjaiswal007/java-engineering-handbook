# Elevator System LLD - Java 17

## Run
```bash
javac -d out src/main/java/com/example/elevator/*.java
java -cp out com.example.elevator.Main
```

## Design patterns
- **Strategy**: `ElevatorScheduler`, `NearestElevatorScheduler`, `SmartElevatorScheduler`
- **Factory**: `ElevatorSystemFactory`
- **Facade**: `ElevatorSystem`
- **State modeling**: `ElevatorState` and `Direction` enums (not the full State class pattern)

## Responsibilities
- `Elevator`: state, passengers and ordered destination floors.
- `ElevatorController`: movement and door-cycle orchestration for one elevator.
- `ElevatorDispatcher`: routes hall calls to an elevator.
- `ElevatorScheduler`: pluggable elevator-selection policy.
- `ElevatorSystem`: simple client-facing API.

## Scope
Educational in-memory starter implementation, not a safety-certified production controller.
Production work needs safety interlocks, atomic capacity reservations, separate pickup and
destination request models, stronger direction-aware scheduling, failure recovery,
starvation prevention and concurrency tests.


## Concurrent request demo (ExecutorService)

Run the concurrent hall-call example:

```bash
javac -d out src/main/java/com/example/elevator/*.java
java -cp out com.example.elevator.ConcurrentRequestDemo
```

`ConcurrentRequestDemo` uses a fixed thread pool and `invokeAll()` to submit
multiple passenger requests concurrently. The shared `ElevatorDispatcher`
synchronizes the scheduling-and-assignment critical section.

This is an in-process teaching example. It does not model a production-grade
reservation service, distributed locking, asynchronous movement workers,
cancellation, retries, or full-capacity reservation.
