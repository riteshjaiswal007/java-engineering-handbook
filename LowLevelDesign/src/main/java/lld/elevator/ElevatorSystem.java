package lld.elevator;
import java.util.List;
/** FACADE PATTERN: simple client API that hides dispatcher/controller details. */
public class ElevatorSystem {
    private final ElevatorDispatcher dispatcher;
    public ElevatorSystem(ElevatorDispatcher dispatcher){this.dispatcher=dispatcher;}
    public Elevator requestElevator(int floor,Direction direction){
        return dispatcher.dispatch(new ElevatorRequest(floor,direction));
    }
    public void selectDestination(int elevatorId,int floor){dispatcher.selectDestination(elevatorId,floor);}
    public void moveAllElevatorsOneStep(){dispatcher.moveAllElevatorsOneStep();}
    public List<Elevator> getElevators(){return dispatcher.getElevators();}
}
