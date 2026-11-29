package lld.elevator;
import java.util.*;

/**
 * Elevator domain object. TreeSet stores unique, ordered stops.
 * Synchronized methods protect mutable in-memory state in this learning example.
 */
public class Elevator {
    private final int id, minFloor, maxFloor, capacity;
    private int currentFloor, passengerCount;
    private Direction direction = Direction.IDLE;
    private ElevatorState state = ElevatorState.IDLE;
    private final NavigableSet<Integer> stops = new TreeSet<>();

    public Elevator(int id, int initialFloor, int minFloor, int maxFloor, int capacity) {
        if (id <= 0 || minFloor > maxFloor || initialFloor < minFloor ||
                initialFloor > maxFloor || capacity <= 0)
            throw new IllegalArgumentException("Invalid elevator configuration");
        this.id=id; this.currentFloor=initialFloor; this.minFloor=minFloor;
        this.maxFloor=maxFloor; this.capacity=capacity;
    }

    public synchronized void addStop(int floor) {
        validateFloor(floor);
        stops.add(floor);
        if (state == ElevatorState.IDLE && floor != currentFloor) {
            direction = floor > currentFloor ? Direction.UP : Direction.DOWN;
            state = ElevatorState.MOVING;
        }
    }

    /** Move one floor; true means a stop was reached and doors should open. */
    public synchronized boolean moveOneFloor() {
        if (state == ElevatorState.OUT_OF_SERVICE || state == ElevatorState.DOOR_OPEN) return false;
        Integer target = nextStop();
        if (target == null) { state=ElevatorState.IDLE; direction=Direction.IDLE; return false; }
        if (target == currentFloor) { stops.remove(currentFloor); state=ElevatorState.DOOR_OPEN; return true; }
        currentFloor += Integer.compare(target, currentFloor);
        state = ElevatorState.MOVING;
        if (currentFloor == target) {
            stops.remove(currentFloor); state=ElevatorState.DOOR_OPEN; return true;
        }
        return false;
    }

    /** LOOK-style sweep: serve stops in current direction, then reverse. */
    private Integer nextStop() {
        if (stops.isEmpty()) return null;
        if (direction == Direction.IDLE)
            direction = stops.first() >= currentFloor ? Direction.UP : Direction.DOWN;
        if (direction == Direction.UP) {
            Integer above=stops.ceiling(currentFloor);
            if (above != null) return above;
            direction=Direction.DOWN;
        }
        if (direction == Direction.DOWN) {
            Integer below=stops.floor(currentFloor);
            if (below != null) return below;
            direction=Direction.UP;
        }
        return direction == Direction.UP ? stops.ceiling(currentFloor) : stops.floor(currentFloor);
    }

    public synchronized void closeDoor() {
        if (state == ElevatorState.OUT_OF_SERVICE) return;
        if (stops.isEmpty()) { state=ElevatorState.IDLE; direction=Direction.IDLE; }
        else state=ElevatorState.MOVING;
    }
    public synchronized void boardPassenger() {
        if (state == ElevatorState.OUT_OF_SERVICE) throw new IllegalStateException("Out of service");
        if (passengerCount >= capacity) throw new IllegalStateException("Elevator full");
        passengerCount++;
    }
    public synchronized void removePassenger() {
        if (passengerCount == 0) throw new IllegalStateException("Elevator empty");
        passengerCount--;
    }
    public synchronized boolean canAcceptRequest() {
        return state != ElevatorState.OUT_OF_SERVICE && passengerCount < capacity;
    }
    public synchronized void markOutOfService() {
        state=ElevatorState.OUT_OF_SERVICE; direction=Direction.IDLE; stops.clear();
    }
    public synchronized int getCurrentFloor(){return currentFloor;}
    public synchronized Direction getDirection(){return direction;}
    public synchronized ElevatorState getState(){return state;}
    public synchronized int getPassengerCount(){return passengerCount;}
    public synchronized int getPendingStopCount(){return stops.size();}
    public synchronized NavigableSet<Integer> getStopsSnapshot(){
        return Collections.unmodifiableNavigableSet(new TreeSet<>(stops));
    }
    public int getId(){return id;}
    private void validateFloor(int floor){
        if(floor<minFloor || floor>maxFloor) throw new IllegalArgumentException("Invalid floor: "+floor);
    }
    @Override public synchronized String toString(){
        return "Elevator{id=%d, floor=%d, direction=%s, state=%s, passengers=%d, stops=%s}"
                .formatted(id,currentFloor,direction,state,passengerCount,stops);
    }
}
