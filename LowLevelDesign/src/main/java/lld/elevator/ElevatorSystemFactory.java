package lld.elevator;
import java.util.ArrayList;
import java.util.List;
/** FACTORY PATTERN: centralizes creation and wiring of elevators/controllers. */
public final class ElevatorSystemFactory {
    private ElevatorSystemFactory(){}
    public static ElevatorSystem create(int count,int minFloor,int maxFloor,
                                        int capacity,ElevatorScheduler scheduler){
        if(count<=0) throw new IllegalArgumentException("Elevator count must be positive");
        List<ElevatorController> controllers=new ArrayList<>();
        for(int id=1;id<=count;id++){
            Elevator e=new Elevator(id,minFloor,minFloor,maxFloor,capacity);
            controllers.add(new ElevatorController(e));
        }
        return new ElevatorSystem(new ElevatorDispatcher(controllers,scheduler));
    }
}
