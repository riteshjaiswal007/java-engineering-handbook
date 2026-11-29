package lld.elevator;
/** Controls movement and door-cycle orchestration for one elevator. */
public class ElevatorController {
    private final Elevator elevator;
    public ElevatorController(Elevator elevator){this.elevator=elevator;}
    public synchronized void addStop(int floor){elevator.addStop(floor);}
    public synchronized void selectDestination(int floor){elevator.addStop(floor);}

    /** One simulation tick: close an open door, otherwise move one floor. */
    public synchronized void moveOneStep(){
        if(elevator.getState()==ElevatorState.OUT_OF_SERVICE) return;
        if(elevator.getState()==ElevatorState.DOOR_OPEN){
            System.out.printf("Elevator %d: doors CLOSED at %d%n",elevator.getId(),elevator.getCurrentFloor());
            elevator.closeDoor(); return;
        }
        if(elevator.moveOneFloor())
            System.out.printf("Elevator %d: doors OPEN at %d%n",elevator.getId(),elevator.getCurrentFloor());
    }
    public Elevator getElevator(){return elevator;}
}
