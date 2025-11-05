import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class Junction extends Thread {
    private final List<Road> entryRoads;
    private final Road exitRoad;
    private final int greenTime;
    private final String name;
    private volatile boolean running = true;

    public Junction(List<Road> entryRoads, Road exitRoad, int greenTime, String name) {
        this.entryRoads = entryRoads;
        this.exitRoad = exitRoad;
        this.greenTime = greenTime;
        this.name = name;
    }

    public void stopJunction() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        try (FileWriter logWriter = new FileWriter("junction_log.txt", true)) { // Append mode
            while (running) {
                for (Road road : entryRoads) {
                    int timeMinutes = Clock.getCurrentTime() / 60;
                    int timeSeconds = Clock.getCurrentTime() % 60;
                    String timeFormatted = String.format("Time: %02dm%02ds - Junction %s:", timeMinutes, timeSeconds, name);

                    int carsThrough = 0;
                    for (int i = 0; i < 12 && running; i++) {
                        Vehicle vehicle = road.removeVehicle();
                        if (vehicle != null && exitRoad.addVehicle(vehicle)) {
                            carsThrough++;
                        }
                    }

                    int remainingQueue = road.getQueueSize();
                    String logEntry = String.format("%d cars through from %s, %d cars waiting.\n", 
                                                    carsThrough, road.getDirection(), remainingQueue);

                    // Check for gridlock
                    if (carsThrough == 0 && remainingQueue > 0) {
                        logEntry += "GRIDLOCK, unable to move cars!\n";
                    }

                    // Write to console & log file
                    System.out.print(timeFormatted + logEntry);
                    logWriter.write(timeFormatted + logEntry);
                    logWriter.flush(); // Ensure it writes immediately

                    Thread.sleep(greenTime * 1000); // Traffic light duration
                }
            }
        } catch (IOException | InterruptedException e) {
            System.out.println(name + " Junction stopped.");
        }
    }
}
