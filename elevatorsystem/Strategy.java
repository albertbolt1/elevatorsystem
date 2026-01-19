package elevatorsystem;

import java.util.List;

public interface Strategy {
    Elevator selectElevator(List<Elevator> elevators, ExternalRequest request);
}
