package concurrent.programming.ct074.pkg3.pkg2;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

class Runway {
    private boolean runwayOccupied = false;

    public synchronized void land(String aircraftName) {
        while (runwayOccupied) {
            try {
                System.out.println("Runway: Plane " + aircraftName + " waiting to land. Runway occupied.");
                wait(); // Wait until the runway is available
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Implement landing logic
        System.out.println("Runway: Plane " + aircraftName + " is landing.");
        runwayOccupied = true;
    }

    public synchronized void takeOff(String aircraftName) {
        // Implement take-off logic
        System.out.println("Runway: Plane " + aircraftName + " is taking off.");

        runwayOccupied = false;
        notify(); // Notify waiting planes that the runway is available
    }
}

class RefuelTruck {
    public void refuel(String aircraftName) {
        // Implement refueling logic
        System.out.println("RefuelTruck: Refueling Plane " + aircraftName);
    }
}

class Gate {
    private boolean gateOccupied = false;

    public synchronized void embark(String aircraftName) {
        while (gateOccupied) {
            try {
                System.out.println("Gate: Plane " + aircraftName + " waiting to embark. Gate occupied.");
                wait(); // Wait until the gate is available
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Implement embark logic
        System.out.println("Gate: Plane " + aircraftName + " is embarking.");
        gateOccupied = true;
    }

    public synchronized void disembark(String aircraftName) {
        // Implement disembark logic
        System.out.println("Gate: Plane " + aircraftName + " is disembarking.");

        gateOccupied = false;
        notify(); // Notify waiting planes that the gate is available
    }

    public synchronized boolean isOccupied() {
        return gateOccupied;
    }

    public void refuel(String aircraftName, RefuelTruck refuelTruck) {
        synchronized (refuelTruck) {
            // Only one plane can be refueled at a time
            refuelTruck.refuel(aircraftName);
        }
    }
}

class Plane implements Runnable {
    private final Runway assignedRunway;
    private final Gate assignedGate;
    private final RefuelTruck assignedRefuelTruck;
    private final String aircraftName;

    public Plane(Runway assignedRunway, Gate assignedGate, RefuelTruck assignedRefuelTruck, String aircraftName) {
        this.assignedRunway = assignedRunway;
        this.assignedGate = assignedGate;
        this.assignedRefuelTruck = assignedRefuelTruck;
        this.aircraftName = aircraftName;
    }

    @Override
    public void run() {
        long startTime = System.currentTimeMillis();
        // Implement plane actions (land, take off, etc.)
        assignedRunway.land(aircraftName);
        assignedGate.embark(aircraftName);
        assignedGate.disembark(aircraftName);
        assignedGate.refuel(aircraftName, assignedRefuelTruck);
        assignedRunway.takeOff(aircraftName);

        long endTime = System.currentTimeMillis();
        long waitingTime = endTime - startTime;
        ConcurrentProgrammingCT07432.planeWaitingTimes.add(waitingTime);
        ConcurrentProgrammingCT07432.totalPlanesServed.incrementAndGet();
        ConcurrentProgrammingCT07432.totalPassengersBoarded.addAndGet(50); // Assuming each plane accommodates 50 passengers
    }
}

public class ConcurrentProgrammingCT07432 {
    static final List<Long> planeWaitingTimes = new ArrayList<>();
    static final AtomicInteger totalPlanesServed = new AtomicInteger(0);
    static final AtomicInteger totalPassengersBoarded = new AtomicInteger(0);

    public static void main(String[] args) {
        System.out.println("------------------------");
        System.out.println("Name TP123456");
        System.out.println("intake code: XYZ");
        System.out.println("------------------------");
        Runway runway = new Runway();
        Gate gate1 = new Gate();
        Gate gate2 = new Gate();
        RefuelTruck refuelTruck = new RefuelTruck();

        ExecutorService executor = Executors.newFixedThreadPool(3); // Adjust the pool size as needed

        // Generate planes with random arrival times
        for (int i = 1; i <= 6; i++) {
            Plane plane = new Plane(runway, i % 2 == 0 ? gate1 : gate2, refuelTruck, "Plane " + i);
            executor.execute(plane);
            try {
                Thread.sleep((long) (Math.random() * 3000)); // Random arrival time
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES); // Ensure the simulation doesn't run indefinitely
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Add statistics and sanity checks here
        checkGates(gate1, gate2);
        printStatistics();
    }

    private static void checkGates(Gate gate1, Gate gate2) {
        if (!gate1.isOccupied() && !gate2.isOccupied()) {
            System.out.println("Sanity Check: All gates are empty.");
        } else {
            System.out.println("Sanity Check: All gates should be empty, but at least one gate is still occupied.");
        }
    }

    private static void printStatistics() {
        long maxWaitingTime = planeWaitingTimes.stream().max(Long::compare).orElse(0L);
        long minWaitingTime = planeWaitingTimes.stream().min(Long::compare).orElse(0L);
        double avgWaitingTime = planeWaitingTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);

        System.out.println("Maximum Waiting Time for a Plane: " + maxWaitingTime + " milliseconds");
        System.out.println("Minimum Waiting Time for a Plane: " + minWaitingTime + " milliseconds");
        System.out.println("Average Waiting Time for a Plane: " + avgWaitingTime + " milliseconds");

        System.out.println("Number of Planes Served: " + totalPlanesServed.get());
        System.out.println("Number of Passengers Boarded: " + totalPassengersBoarded.get());
    }
}
