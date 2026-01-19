package elevatorsystem;

public class SameDirectionStrategy implements Strategy {

    @Override
    public Elevator selectElevator(java.util.List<Elevator> elevators, ExternalRequest request) {
        for (Elevator elevator : elevators) {
            if (elevator.getElevatorState() == ElevatorState.IDLE ||
                (elevator.getElevatorState() == ElevatorState.MOVINGUP && request.getDirection() == Direction.UP && elevator.getCurrentFloor() <= request.getFloor()) ||
                (elevator.getElevatorState() == ElevatorState.MOVINGDOWN && request.getDirection() == Direction.DOWN && elevator.getCurrentFloor() >= request.getFloor())) {
                return elevator;
            }
        }
        return null;
    }
    
}
