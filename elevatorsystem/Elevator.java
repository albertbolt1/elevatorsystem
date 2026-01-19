package elevatorsystem;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

enum DoorState {
    OPEN,
    CLOSED
}

enum ElevatorState {
    IDLE,
    MOVINGUP,
    MOVINGDOWN,
    STOPPED
}

public class Elevator implements Runnable {

    private int id;
    private int capacity;
    private int currentLoad;
    volatile private int currentFloor;
    volatile private ElevatorState elevatorState;
    volatile private DoorState doorState;
    private NavigableSet<Integer> requestedFloors;

    public Elevator(int id, int capacity) {
        this.id = id;
        this.capacity = capacity;
        this.currentFloor = 0;
        this.currentLoad = 0;
        this.elevatorState = ElevatorState.IDLE;
        this.doorState = DoorState.CLOSED;
        this.requestedFloors = new ConcurrentSkipListSet<>();
    }

    public void requestFloor(int floor) {
        System.out.println("[REQ] Floor " + floor + " requested");
        requestedFloors.add(floor);
    }

    public int getId() {
        return id;
    }

    private void log(String msg) {
        System.out.println("[Elevator-" + id + "] " + msg);
    }


    public int getCurrentFloor() {
        return currentFloor;
    }



    public ElevatorState getElevatorState()
    {
        return elevatorState;
    }

    public void openDoor() {
        doorState = DoorState.OPEN;
        log("Door OPENED at floor " + currentFloor);
    }

    public void closeDoor() {
        doorState = DoorState.CLOSED;
        log("Door CLOSED at floor " + currentFloor);
    }

    private boolean floorsAbovePresent() {
        return !requestedFloors.tailSet(currentFloor, false).isEmpty();
    }

    private boolean floorsBelowPresent() {
        return !requestedFloors.headSet(currentFloor, false).isEmpty();
    }

    private boolean currentFloorPresent() {
        return requestedFloors.contains(currentFloor);
    }

    private void setElevatorState(ElevatorState state) {
        log("State change: " + elevatorState + " → " + state);
        this.elevatorState = state;
    }

    public void run() {
        log("Elevator started");
        while (true) {
            try {
                switch (elevatorState) {
                    case IDLE -> handleIdleState();
                    case MOVINGUP -> handleMovingUpState();
                    case MOVINGDOWN -> handleMovingDownState();
                    case STOPPED -> handleStoppedState();
                }
            } catch (Exception e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void handleStoppedState() throws InterruptedException {
        openDoor();
        Thread.sleep(2000);
        closeDoor();

        requestedFloors.remove(currentFloor);

        if (floorsAbovePresent()) {
            setElevatorState(ElevatorState.MOVINGUP);
        } else if (floorsBelowPresent()) {
            setElevatorState(ElevatorState.MOVINGDOWN);
        } else {
            setElevatorState(ElevatorState.IDLE);
        }
    }

    private void handleMovingUpState() throws InterruptedException {
        if (currentFloorPresent()) {
            setElevatorState(ElevatorState.STOPPED);
            return;
        }

        if (floorsAbovePresent()) {
            log("Moving UP from floor " + currentFloor + " to " + (currentFloor + 1));
            Thread.sleep(1000);
            currentFloor++;
        } else if (floorsBelowPresent()) {
            setElevatorState(ElevatorState.MOVINGDOWN);
        } else {
            setElevatorState(ElevatorState.IDLE);
        }
    }

    private void handleMovingDownState() throws InterruptedException {
        if (currentFloorPresent()) {
            setElevatorState(ElevatorState.STOPPED);
            return;
        }

        if (floorsBelowPresent()) {
            log("Moving DOWN from floor " + currentFloor + " to " + (currentFloor - 1));
            Thread.sleep(1000);
            currentFloor--;
        } else if (floorsAbovePresent()) {
            setElevatorState(ElevatorState.MOVINGUP);
        } else {
            setElevatorState(ElevatorState.IDLE);
        }
    }

    private void handleIdleState() throws InterruptedException {
        if (floorsAbovePresent()) {
            log("Idle → Request detected above");
            Thread.sleep(1000);
            setElevatorState(ElevatorState.MOVINGUP);
            currentFloor++;
        } else if (floorsBelowPresent()) {
            log("Idle → Request detected below");
            Thread.sleep(1000);
            setElevatorState(ElevatorState.MOVINGDOWN);
            currentFloor--;
        } else {
            // remain idle
            Thread.sleep(500);
        }
    }
}