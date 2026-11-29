package lld.elevator;
import java.util.List;
/** Coordinates hall calls: asks scheduler to choose, then assigns pickup stop. */
public class ElevatorDispatcher {
    private final List<ElevatorController> controllers;
    private final ElevatorScheduler scheduler;
    public ElevatorDispatcher(List<ElevatorController> controllers,ElevatorScheduler scheduler){
        this.controllers=List.copyOf(controllers); this.scheduler=scheduler;
    }
    /** Serializes selection + assignment for concurrent callers in this JVM. */
    public synchronized Elevator dispatch(ElevatorRequest request){
        List<Elevator> elevators=controllers.stream().map(ElevatorController::getElevator).toList();
        Elevator selected=scheduler.selectElevator(request,elevators);
        controllerFor(selected.getId()).addStop(request.sourceFloor());
        System.out.printf("Dispatcher: floor %d (%s) -> elevator %d%n",
                request.sourceFloor(),request.direction(),selected.getId());
        return selected;
    }
    public void selectDestination(int id,int floor){controllerFor(id).selectDestination(floor);}
    public void moveAllElevatorsOneStep(){controllers.forEach(ElevatorController::moveOneStep);}
    public List<Elevator> getElevators(){return controllers.stream().map(ElevatorController::getElevator).toList();}
    private ElevatorController controllerFor(int id){
        return controllers.stream().filter(c->c.getElevator().getId()==id).findFirst()
            .orElseThrow(()->new IllegalArgumentException("Unknown elevator: "+id));
    }
}
