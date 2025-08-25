package Model;

public class Event {
    private int id;
    private String name;
    private String organizer;
    private String eventType;
    private String date;
    private String schedule;
    private int attendees;
    private boolean depositPaid;
    private Hall assignedHall;

    public Event(int id, String name, String organizer, String eventType,
                 String date, String schedule, int attendees) {
        this.id = id;
        this.name = name;
        this.organizer = organizer;
        this.eventType = eventType;
        this.date = date;
        this.schedule = schedule;
        this.attendees = attendees;
        this.depositPaid = false; // New events don't have deposit paid initially
        this.assignedHall = null; // No hall assigned initially
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public int getAttendees() {
        return attendees;
    }

    public void setAttendees(int attendees) {
        this.attendees = attendees;
    }

    public boolean isDepositPaid() {
        return depositPaid;
    }

    public void setDepositPaid(boolean depositPaid) {
        this.depositPaid = depositPaid;
    }

    public Hall getAssignedHall() {
        return assignedHall;
    }

    public void setAssignedHall(Hall assignedHall) {
        this.assignedHall = assignedHall;
    }

    @Override
    public String toString() {
        String hallInfo = (assignedHall != null) ?
                "Hall #" + assignedHall.getNumber() : "No hall assigned";

        return String.format("Event #%d: %s | Organizer: %s | Type: %s | Date: %s | Time: %s | " +
                        "Attendees: %d | Deposit: %s | %s",
                id, name, organizer, eventType, date, schedule, attendees,
                (depositPaid ? "Paid" : "Pending"), hallInfo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Event event = (Event) obj;
        return id == event.id;
    }
}