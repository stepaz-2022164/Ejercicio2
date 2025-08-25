package Model;


public class WaitingList {
    // Private attributes for encapsulation
    private Event[] pendingEvents;
    private int maxCapacity;
    private int currentSize;

    public WaitingList(int maxCapacity) {
        this.maxCapacity = maxCapacity;
        this.currentSize = 0;
        this.pendingEvents = new Event[maxCapacity];
    }

    public Event[] getPendingEvents() {
        return pendingEvents;
    }

    public void setPendingEvents(Event[] pendingEvents) {
        this.pendingEvents = pendingEvents;
        // Update current size based on non-null events
        this.currentSize = 0;
        if (pendingEvents != null) {
            for (Event event : pendingEvents) {
                if (event != null) {
                    this.currentSize++;
                }
            }
        }
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
        // Resize array if necessary
        if (pendingEvents == null || pendingEvents.length != maxCapacity) {
            Event[] newArray = new Event[maxCapacity];
            if (pendingEvents != null) {
                int copyLength = Math.min(pendingEvents.length, maxCapacity);
                for (int i = 0; i < copyLength; i++) {
                    newArray[i] = pendingEvents[i];
                }
            }
            this.pendingEvents = newArray;
        }
    }

    public int getCurrentSize() {
        return currentSize;
    }

    public void setCurrentSize(int currentSize) {
        this.currentSize = Math.max(0, Math.min(currentSize, maxCapacity));
    }

    public boolean isFull() {
        return currentSize >= maxCapacity;
    }

    public boolean isEmpty() {
        return currentSize == 0;
    }

    public int getAvailableSpots() {
        return maxCapacity - currentSize;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Waiting List Status: %d/%d events pending\n",
                currentSize, maxCapacity));

        if (currentSize == 0) {
            sb.append("No events currently waiting.");
        } else {
            sb.append("Pending Events:\n");
            for (int i = 0; i < currentSize && i < pendingEvents.length; i++) {
                if (pendingEvents[i] != null) {
                    sb.append(String.format("%d. %s (ID: %d) - %s\n",
                            i + 1, pendingEvents[i].getName(),
                            pendingEvents[i].getId(), pendingEvents[i].getDate()));
                }
            }
        }

        return sb.toString();
    }
}