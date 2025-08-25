package Model;

public class Reservation {
    private int reservationId;
    private Event event;
    private Hall hall;
    private String reservationDate;
    private String status;
    private double totalCost;

    public Reservation(int reservationId, Event event, Hall hall, String reservationDate) {
        this.reservationId = reservationId;
        this.event = event;
        this.hall = hall;
        this.reservationDate = reservationDate;
        this.status = "pending";
        this.totalCost = 0.0;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Hall getHall() {
        return hall;
    }

    public void setHall(Hall hall) {
        this.hall = hall;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(String reservationDate) {
        this.reservationDate = reservationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        String eventName = (event != null) ? event.getName() : "Unknown Event";
        String hallInfo = (hall != null) ? "Hall #" + hall.getNumber() : "No Hall";

        return String.format("Reservation #%d | Event: %s | %s | Reserved on: %s | Status: %s | Total Cost: $%.2f",
                reservationId, eventName, hallInfo, reservationDate,
                status.toUpperCase(), totalCost);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Reservation that = (Reservation) obj;
        return reservationId == that.reservationId;
    }
}