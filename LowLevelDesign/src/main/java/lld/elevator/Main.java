package lld.elevator;
/** Runnable demonstration of pickup and destination flow. */
public class Main {
    public static void main(String[] args){
        // Swap SmartElevatorScheduler with NearestElevatorScheduler without changing dispatcher.
        ElevatorScheduler scheduler=new SmartElevatorScheduler();
        ElevatorSystem system=ElevatorSystemFactory.create(4,0,9,10,scheduler);

        // Passenger requests pickup at floor 5, travelling UP.
        Elevator assigned=system.requestElevator(5,Direction.UP);
        for(int tick=1;tick<=20;tick++){
            System.out.println("--- Pickup tick "+tick+" ---");
            system.moveAllElevatorsOneStep();
            if(assigned.getState()==ElevatorState.DOOR_OPEN && assigned.getCurrentFloor()==5) break;
        }

        // Passenger boards and selects destination floor 8.
        assigned.boardPassenger();
        system.selectDestination(assigned.getId(),8);
        for(int tick=1;tick<=20;tick++){
            System.out.println("--- Destination tick "+tick+" ---");
            system.moveAllElevatorsOneStep();
            if(assigned.getState()==ElevatorState.DOOR_OPEN && assigned.getCurrentFloor()==8) break;
        }
        assigned.removePassenger();
        System.out.println("--- Final status ---");
        system.getElevators().forEach(System.out::println);
    }
}
