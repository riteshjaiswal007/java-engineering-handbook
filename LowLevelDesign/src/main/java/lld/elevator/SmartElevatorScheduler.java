package lld.elevator;
import java.util.Comparator;
import java.util.List;
/**
 * STRATEGY: illustrative score based on distance, direction mismatch and queued stops.
 * For production, estimate arrival time and check whether the call is ahead in the sweep.
 */
public class SmartElevatorScheduler implements ElevatorScheduler {
    private static final int DIRECTION_PENALTY=20, STOP_WEIGHT=5;
    public Elevator selectElevator(ElevatorRequest request,List<Elevator> elevators){
        return elevators.stream().filter(Elevator::canAcceptRequest)
            .min(Comparator.comparingInt(e->score(e,request)))
            .orElseThrow(()->new IllegalStateException("No elevator available"));
    }
    private int score(Elevator e,ElevatorRequest r){
        int distance=Math.abs(e.getCurrentFloor()-r.sourceFloor());
        boolean opposite=e.getDirection()!=Direction.IDLE && e.getDirection()!=r.direction();
        return distance+(opposite?DIRECTION_PENALTY:0)+e.getPendingStopCount()*STOP_WEIGHT;
    }
}
