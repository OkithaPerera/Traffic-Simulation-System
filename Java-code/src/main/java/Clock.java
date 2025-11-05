import java.util.List;

public class Clock extends Thread {
    private static int time = 0;
    private volatile boolean running = true;
    private List<CarPark> carParks;

    public Clock(List<CarPark> carParks) {
        this.carParks = carParks;
    }

    public synchronized int getTime() {
        return time;
    }

    public synchronized static int getCurrentTime() {
        return time;
    }

    @Override
    public void run() {
        while (time < 3600 && running) {
            try {
                Thread.sleep(1000);  // 1 second real-time = 10 seconds simulation time
                time += 10;
                System.out.println("[Clock] Time: " + time + " seconds passed.");

                // Check if 10 simulation minutes (600 seconds) have passed
                if (time % 600 == 0) {
                    printCarParkStatus();
                }

            } catch (InterruptedException e) {
                System.out.println("[Clock] Interrupted.");
                break;
            }
        }
        running = false;
        System.out.println("[Clock] Simulation finished.");
    }

    public boolean isRunning() {
        return running;
    }

    public void stopClock() {
        running = false;
    }

    private void printCarParkStatus() {
        int minutes = time / 60;
        
        // First line with "Time: --m" and the first car park in the same line
        System.out.printf("Time: %02dm     %-25s %03d Spaces\n",
                          minutes, carParks.get(0).getCarParkName() + ":", carParks.get(0).getRemainingSpaces());
    
        // Print the rest of the car parks on new lines
        for (int i = 1; i < carParks.size(); i++) {
            System.out.printf("              %-25s %03d Spaces\n",
                              carParks.get(i).getCarParkName() + ":", carParks.get(i).getRemainingSpaces());
        }
        System.out.println(); // Extra space for readability
    }    
          
}
