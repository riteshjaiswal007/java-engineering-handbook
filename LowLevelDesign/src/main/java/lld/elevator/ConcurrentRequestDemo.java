package lld.elevator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Demonstrates concurrent hall-call requests using ExecutorService.
 *
 * Each worker submits a request at the same time. ElevatorDispatcher.dispatch()
 * serializes the selection + assignment operation, so two workers cannot make
 * their scheduling decision from the same unreserved snapshot in this JVM.
 *
 * This demonstrates concurrent request submission, not parallel elevator
 * movement. A real system would run movement independently and use stronger
 * reservation, capacity and failure-management rules.
 */
public class ConcurrentRequestDemo {

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        ElevatorScheduler scheduler = new SmartElevatorScheduler();

        // Factory creates a shared system with four elevators.
        ElevatorSystem system =
                ElevatorSystemFactory.create(4, 0, 9, 10, scheduler);

        // A fixed pool simulates multiple passengers making requests concurrently.
        ExecutorService executor = Executors.newFixedThreadPool(6);

        List<Callable<String>> requests = List.of(
                () -> submitRequest(system, 2, Direction.UP),
                () -> submitRequest(system, 8, Direction.DOWN),
                () -> submitRequest(system, 4, Direction.UP),
                () -> submitRequest(system, 7, Direction.DOWN),
                () -> submitRequest(system, 1, Direction.UP),
                () -> submitRequest(system, 5, Direction.DOWN)
        );

        try {
            // invokeAll submits all tasks and waits for all of them to complete.
            List<Future<String>> results = executor.invokeAll(requests);

            // Future.get() retrieves each result and propagates task failures.
            for (Future<String> result : results) {
                System.out.println(result.get());
            }
        } finally {
            // Always shut down the thread pool to avoid leaving worker threads alive.
            executor.shutdown();
        }

        System.out.println("\\nElevator state after concurrent assignments:");
        system.getElevators().forEach(System.out::println);
    }

    private static String submitRequest(
            ElevatorSystem system, int floor, Direction direction) {

        // Each task calls the same shared ElevatorSystem instance.
        Elevator assigned = system.requestElevator(floor, direction);

        return "Passenger request floor=" + floor
                + ", direction=" + direction
                + " assigned to elevator=" + assigned.getId();
    }
}
