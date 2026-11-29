package lld.elevator;
import java.util.Comparator;
import java.util.List;
/** STRATEGY: select closest eligible elevator; tie-break by lower elevator ID. */
public class NearestElevatorScheduler implements ElevatorScheduler {
    public Elevator selectElevator(ElevatorRequest request,List<Elevator> elevators){
        return elevators.stream().filter(Elevator::canAcceptRequest)
            .min(Comparator.comparingInt((Elevator e)->Math.abs(e.getCurrentFloor()-request.sourceFloor()))
                .thenComparingInt(Elevator::getId))
            .orElseThrow(()->new IllegalStateException("No elevator available"));
    }
}
