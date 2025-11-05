import java.util.ArrayList;
import java.util.List;

public class CarPark extends Thread {
    private final Road road;
    private final int capacity;
    private int parkedCars = 0;
    private final String name;
    private volatile boolean running = true;
    private final List<Integer> journeyTimes = new ArrayList<>(); // List to store journey times

    public CarPark(String name, Road road, int capacity) {
        this.road = road;
        this.capacity = capacity;
        this.name = name;
    }

    public void stopCarPark() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        try {
            while (running && parkedCars < capacity) {
                Vehicle vehicle = road.removeVehicle();
                if (vehicle != null) {
                    parkedCars++;
                    int journeyTime = Clock.getCurrentTime() - vehicle.getEntryTime(); // ✅ Ensure both times are in simulation seconds
                    if (journeyTime >= 0) { // ✅ Prevent negative values
                        journeyTimes.add(journeyTime);
                    }

                    System.out.println("Car parked in " + name + ". Total: " + parkedCars);
                    Thread.sleep(12000); // Simulated parking time
                }
            }
        } catch (InterruptedException e) {
            System.out.println(name + " CarPark stopped.");
        }
    }

    public int getTotalVehiclesParked() {
        return parkedCars;
    }

    public int getRemainingSpaces() {
        return capacity - parkedCars;
    }

    public String getCarParkName() {
        return name;
    }

    public double getAverageJourneyTime() {
        if (journeyTimes.isEmpty()) return 0;
        return journeyTimes.stream().mapToInt(Integer::intValue).average().orElse(0);
    }
}
