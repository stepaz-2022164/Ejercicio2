package Model;

public class Hall {
    private int number;
    private int capacity;
    private double hourlyRate;
    private boolean available;
    private String[] allowedEventTypes;

    public Hall(int number, int capacity, double hourlyRate, String[] allowedEventTypes) {
        this.number = number;
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.allowedEventTypes = allowedEventTypes;
        this.available = true; // New halls are available by default
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String[] getAllowedEventTypes() {
        return allowedEventTypes;
    }

    public void setAllowedEventTypes(String[] allowedEventTypes) {
        this.allowedEventTypes = allowedEventTypes;
    }

    @Override
    public String toString() {
        StringBuilder eventTypes = new StringBuilder();
        if (allowedEventTypes != null) {
            for (int i = 0; i < allowedEventTypes.length; i++) {
                eventTypes.append(allowedEventTypes[i]);
                if (i < allowedEventTypes.length - 1) {
                    eventTypes.append(", ");
                }
            }
        }

        return String.format("Hall #%d - Capacity: %d people - Rate: $%.2f/hour - Available: %s - Event Types: [%s]",
                number, capacity, hourlyRate, (available ? "Yes" : "No"), eventTypes.toString());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Hall hall = (Hall) obj;
        return number == hall.number;
    }
}