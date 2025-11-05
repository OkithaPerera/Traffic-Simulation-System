public class Vehicle {
    private String destination;
    private int entryTime;

    public Vehicle(String destination, int entryTime) {
        this.destination = destination;
        this.entryTime = entryTime;
    }

    public String getDestination() {
        return destination;
    }

    public int getEntryTime() {
        return entryTime;
    }
}
