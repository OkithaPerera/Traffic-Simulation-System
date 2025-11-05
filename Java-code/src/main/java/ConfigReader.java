import java.io.*;
import java.util.*;

public class ConfigReader {
    private String filePath;
    private Map<String, Integer> entryPoints = new HashMap<>();
    private Map<String, Integer> junctions = new HashMap<>();

    public ConfigReader(String filePath) {
        this.filePath = filePath;
        loadConfig();
    }

    private void loadConfig() {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean readingJunctions = false;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Detect JUNCTIONS section
                if (line.equalsIgnoreCase("JUNCTIONS")) {
                    readingJunctions = true;
                    continue;
                }

                // Detect ENTRYPOINTS section
                if (line.equalsIgnoreCase("ENTRYPOINTS")) {
                    readingJunctions = false;
                    continue;
                }

                // Process each line (EntryPoint or Junction)
                String[] parts = line.split("\\s+");
                if (parts.length == 2) {
                    String name = parts[0];
                    int value = Integer.parseInt(parts[1]);

                    if (readingJunctions) {
                        junctions.put(name, value);
                    } else {
                        entryPoints.put(name, value);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading config file: " + e.getMessage());
        }
    }

    // Create EntryPoints from config file
    public List<EntryPoint> createEntryPoints(List<Road> roads) {
        List<EntryPoint> entryPointsList = new ArrayList<>();
        int index = 0; // To assign roads to entry points

        
            for (Map.Entry<String, Integer> entry : entryPoints.entrySet()) {
                entryPointsList.add(new EntryPoint(entry.getKey(), entry.getValue(), roads.get(index).getQueue()));
                index++;
            
        }
        
        return entryPointsList;
    }

    // Create Junctions from config file
    public List<Junction> createJunctions(List<Road> roads) {
        List<Junction> junctionsList = new ArrayList<>();
        int index = 0; // Assign roads as exits
        
        for (Map.Entry<String, Integer> junction : junctions.entrySet()) {
            junctionsList.add(new Junction(roads, roads.get(index), junction.getValue(), junction.getKey()));
            index++;
        }
        return junctionsList;
    }

    // Create CarParks with fixed capacities
    public List<CarPark> createCarParks(List<Road> roads) {
        return Arrays.asList(
                new CarPark("University", roads.get(0), 100),
                new CarPark("Station", roads.get(1), 150),
                new CarPark("Shopping Centre", roads.get(2), 400),
                new CarPark("Industrial Park", roads.get(3), 1000)
        );
    }

    public String getFilePath() {
        return filePath;
    }
}
