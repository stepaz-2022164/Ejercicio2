package Model;

public class Organizer extends User {
    private String companyName;
    private int eventsOrganized;

    public Organizer(String name, String id, String email, String phone, String companyName) {
        super(name, id, email, phone, "Organizer");
        this.companyName = companyName;
        this.eventsOrganized = 0; // New organizers start with 0 events
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public int getEventsOrganized() {
        return eventsOrganized;
    }

    public void setEventsOrganized(int eventsOrganized) {
        this.eventsOrganized = eventsOrganized;
    }

    public void incrementEventsOrganized() {
        this.eventsOrganized++;
    }

    @Override
    public String toString() {
        return String.format("Organizer: %s | ID: %s | Company: %s | Email: %s | Phone: %s | Events Organized: %d",
                name, id, companyName, email, phone, eventsOrganized);
    }
}