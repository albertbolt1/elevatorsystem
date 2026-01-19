package elevatorsystem;

import java.util.List;

public class ElevatorSystem {


    private Strategy strategy;
    private List<Elevator> elevators;


    public ElevatorSystem(Strategy strategy, List<Elevator> elevators) {
        this.strategy = strategy;
        this.elevators = elevators;
    }


    public List<Elevator> getElevators() {
        return elevators;
    }

    public void setElevators(List<Elevator> elevators) {
        this.elevators = elevators;
    }

    public Elevator getElevatorById(int id) {
        for (Elevator elevator : elevators) {
            if (elevator.getId() == id) {
                return elevator;
            }
        }
        return null;
    }

    public void handleRequest(ExternalRequest request) {
        Elevator elevatorId = strategy.selectElevator(elevators, request);
        if(elevatorId != null) {
            elevatorId.requestFloor(request.getFloor());
        }
    }


    public static ElevatorSystem createElevatorSystem() {
        Strategy strategy = new SameDirectionStrategy();
        List<Elevator> elevators = List.of(
                new Elevator(1, 10),
                new Elevator(2, 10),
                new Elevator(3, 10)
        );
        return new ElevatorSystem(strategy, elevators);
    }
}
