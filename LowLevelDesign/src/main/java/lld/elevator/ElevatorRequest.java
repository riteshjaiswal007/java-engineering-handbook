package lld.elevator;
/** External request made by a passenger at a floor. */
public record ElevatorRequest(int sourceFloor, Direction direction) {
    public ElevatorRequest {
        if (direction == null || direction == Direction.IDLE)
            throw new IllegalArgumentException("Direction must be UP or DOWN");
    }
}
