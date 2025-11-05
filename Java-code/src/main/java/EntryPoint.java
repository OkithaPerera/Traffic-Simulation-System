import java.util.concurrent.BlockingQueue;

public class EntryPoint extends Thread {
    private final BlockingQueue<Vehicle> roadQueue;
    private final int carsPerHour;
    private final String name;
    private volatile boolean running = true;
    private static int totalCarsCreated = 0;  // Static counter

    public EntryPoint(String name, int carsPerHour, BlockingQueue<Vehicle> roadQueue) {
        this.name = name;
        this.carsPerHour = carsPerHour;
        this.roadQueue = roadQueue;
    }

    public void stopEntryPoint() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        try {
            while (running) {
                if (roadQueue.remainingCapacity() > 0) {
                    int entryTime = Clock.getCurrentTime();  // ✅ Store entry time in simulation seconds
                    Vehicle vehicle = new Vehicle(name, entryTime);
                    roadQueue.put(vehicle);
                    synchronized (EntryPoint.class) {
                        totalCarsCreated++;  // Increment counter
                    }
                    System.out.println(name + " EntryPoint added a car to road.");
                }
                Thread.sleep(3600000 / carsPerHour);  // Adjusted for real-time scaling
            }
        } catch (InterruptedException e) {
            System.out.println(name + " EntryPoint stopped.");
        }
    }

    public static int getTotalCarsCreated() {
        return totalCarsCreated;
    }
}
