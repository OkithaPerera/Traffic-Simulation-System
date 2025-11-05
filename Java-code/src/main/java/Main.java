import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting Traffic Simulation...");

        // Load configuration from Scenario2.txt
        ConfigReader config = new ConfigReader("../../../config/Scenario1.txt");

        // displaying configuration file name
        System.out.println("Using Configuration file: " + new java.io.File(config.getFilePath()).getName().replace(".txt", ""));

        // Create roads
        List<Road> roads = List.of(
    new Road(50, "North"), 
    new Road(60, "South"), 
    new Road(30, "East"), 
    new Road(44, "Inside Roads") //Summation Capacity of All Inside Roads
);


        // Create entry points, junctions, and car parks
        List<EntryPoint> entryPoints = config.createEntryPoints(roads);
        List<Junction> junctions = config.createJunctions(roads);
        List<CarPark> carParks = config.createCarParks(roads);

        // Now create the clock (pass car parks list)
        Clock clock = new Clock(carParks);

        // Start all threads ONCE
        clock.start();
        entryPoints.forEach(Thread::start);
        junctions.forEach(Thread::start);
        carParks.forEach(Thread::start);

        // Run simulation for 6 real-time minutes
        try {
            Thread.sleep(360_000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Stop all components
        System.out.println("Simulation Ended.");
        clock.stopClock();
        entryPoints.forEach(EntryPoint::stopEntryPoint);
        junctions.forEach(Junction::stopJunction);
        carParks.forEach(CarPark::stopCarPark);

        // Join all threads
        try {
            for (Thread t : entryPoints) t.join();
            for (Thread t : junctions) t.join();
            for (Thread t : carParks) t.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n========== FINAL REPORT ==========");
        int totalCreated = EntryPoint.getTotalCarsCreated();
        int totalParked = carParks.stream().mapToInt(CarPark::getTotalVehiclesParked).sum();
        int totalQueued = roads.stream().mapToInt(Road::getQueueSize).sum();

        System.out.println("Total Cars Created: " + totalCreated);
        System.out.println("Total Cars Parked: " + totalParked);
        System.out.println("Total Cars Currently Queued: " + totalQueued);

        if (totalCreated == (totalParked + totalQueued)) {
            System.out.println("Data Integrity Check Passed!");
        } else {
            System.out.println("Data Mismatch! Some cars may have been lost.");
        }

        // Report per Car Park
        System.out.println("\n======== CAR PARK REPORT ========");
        for (CarPark carPark : carParks) {
            int parkedCars = carPark.getTotalVehiclesParked();
            double avgTimeSeconds = carPark.getAverageJourneyTime();

            if (avgTimeSeconds < 0) {
                avgTimeSeconds = 0;  // ✅ Ensure no negative values
            }

            int minutes = (int) avgTimeSeconds / 60;
            int seconds = (int) avgTimeSeconds % 60;

            System.out.printf("%s: %d Cars parked, average journey time %dm%02ds%n", 
                            carPark.getCarParkName(), parkedCars, minutes, seconds);
        }

        System.out.println("=================================");
    }
}
