package elevatorsystem;

public class ElevatorSystemDemo {


    public static void main(String[] args) {
        System.out.println("Elevator System Demo");


        ElevatorSystem elevatorSystem = ElevatorSystem.createElevatorSystem();


        for (Elevator e : elevatorSystem.getElevators()) {
            new Thread(e, "Elevator-" + e.getId() + "-Thread").start();
        }

        ExternalRequest request1 = new ExternalRequest(3, Direction.UP);
        elevatorSystem.handleRequest(request1);

        elevatorSystem.getElevators().get(0).requestFloor(7);

        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        elevatorSystem.getElevators().get(0).requestFloor(2);

    }
    
}
