import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Road {
    private String direction;
    private BlockingQueue<Vehicle> roadQueue;

    public Road(int capacity, String direction) {
        this.roadQueue = new ArrayBlockingQueue<>(capacity);
        this.direction = direction;
    }

    public synchronized boolean addVehicle(Vehicle vehicle) {
        return roadQueue.offer(vehicle);
    }

    public synchronized Vehicle removeVehicle() {
        return roadQueue.poll();
    }

    public synchronized int getQueueSize() {
        return roadQueue.size();
    }

    public String getDirection() {
        return direction;
    }

    // 🔹 New Method to Expose the Queue
    public BlockingQueue<Vehicle> getQueue() {
        return roadQueue;
    }
}
