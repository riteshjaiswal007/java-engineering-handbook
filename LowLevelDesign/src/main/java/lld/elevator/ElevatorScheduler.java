package lld.elevator;
import java.util.List;
/** STRATEGY PATTERN: contract for interchangeable elevator allocation algorithms. */
public interface ElevatorScheduler {
    Elevator selectElevator(ElevatorRequest request,List<Elevator> elevators);
}
