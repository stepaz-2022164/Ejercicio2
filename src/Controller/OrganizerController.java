package Controller;

import Model.*;
import View.UserInterface;

public class OrganizerController {
    // System components
    private ReservationSystem reservationSystem;
    private UserInterface userInterface;
    private Organizer currentOrganizer;

    public OrganizerController(ReservationSystem reservationSystem, UserInterface userInterface) {
        this.reservationSystem = reservationSystem;
        this.userInterface = userInterface;
        this.currentOrganizer = null;
    }

    public void setCurrentOrganizer(Organizer organizer) {
        this.currentOrganizer = organizer;
    }

    public void requestReservation() {
        if (currentOrganizer == null) {
            userInterface.showError("No organizer logged in.");
            return;
        }

        try {
            userInterface.showMessage("Creating a new event reservation request...");

            // Get event information from user
            Event newEvent = userInterface.getEventInput();
            if (newEvent == null) {
                userInterface.showError("Event creation cancelled.");
                userInterface.waitForEnter();
                return;
            }

            // Validate event data
            if (!validateEventData(newEvent)) {
                userInterface.showError("Event data validation failed.");
                userInterface.waitForEnter();
                return;
            }

            // Set the organizer name to match current user
            newEvent.setOrganizer(currentOrganizer.getName());

            // Add event to system
            if (reservationSystem.addEvent(newEvent)) {
                userInterface.showSuccess("Event created successfully!");

                // Find suitable halls for the event
                Hall[] availableHalls = findAvailableHalls(newEvent.getEventType(), newEvent.getAttendees());

                if (availableHalls.length > 0) {
                    userInterface.showMessage("Available halls for your event:");
                    userInterface.displayHallsList(availableHalls);

                    userInterface.showMessage("Your reservation request has been submitted.");
                    userInterface.showMessage("An employee will review and assign a hall shortly.");

                } else {
                    userInterface.showMessage("No suitable halls are currently available.");
                    userInterface.showMessage("Your event has been added to the waiting list.");

                    // Add to waiting list
                    addEventToWaitingList(newEvent);
                }

            } else {
                userInterface.showError("Failed to create event. System may be full.");
            }

        } catch (Exception e) {
            userInterface.showError("Error processing reservation request: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    public void checkHallAvailability() {
        try {
            userInterface.showMessage("Checking hall availability...");

            // Get search criteria
            String eventType = userInterface.getStringInput("Enter event type: ");
            int capacity = userInterface.getIntInput("Enter minimum capacity needed: ");

            // Find matching halls
            Hall[] availableHalls = findAvailableHalls(eventType, capacity);

            if (availableHalls.length > 0) {
                userInterface.showSuccess("Found " + availableHalls.length + " suitable hall(s):");
                userInterface.displayHallsList(availableHalls);

                // Show detailed information for each hall
                userInterface.showMessage("Detailed hall information:");
                for (Hall hall : availableHalls) {
                    if (hall != null) {
                        userInterface.displayHallInfo(hall);
                    }
                }

            } else {
                userInterface.showMessage("No halls available for your criteria.");
                userInterface.showMessage("Event type: " + eventType);
                userInterface.showMessage("Minimum capacity: " + capacity);
            }

        } catch (Exception e) {
            userInterface.showError("Error checking availability: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    public void viewMyEvents() {
        if (currentOrganizer == null) {
            userInterface.showError("No organizer logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("Your organized events:");

            Event[] allEvents = reservationSystem.getEvents();
            Event[] myEvents = filterEventsByOrganizer(allEvents, currentOrganizer.getName());

            if (myEvents.length > 0) {
                userInterface.displayEventsList(myEvents);

                // Ask if user wants to see details of a specific event
                String viewDetails = userInterface.getStringInput("\nView details of a specific event? (y/n): ");
                if (viewDetails.toLowerCase().equals("y")) {
                    int eventId = userInterface.getIntInput("Enter event ID: ");
                    Event selectedEvent = findEventById(myEvents, eventId);

                    if (selectedEvent != null) {
                        userInterface.displayEventInfo(selectedEvent);
                    } else {
                        userInterface.showError("Event not found in your events list.");
                    }
                }

            } else {
                userInterface.showMessage("You have not organized any events yet.");
            }

        } catch (Exception e) {
            userInterface.showError("Error retrieving your events: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    public void viewMyReservations() {
        if (currentOrganizer == null) {
            userInterface.showError("No organizer logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("Your reservations:");

            Reservation[] allReservations = reservationSystem.getReservations();
            Reservation[] myReservations = filterReservationsByOrganizer(allReservations, currentOrganizer.getName());

            if (myReservations.length > 0) {
                userInterface.displayReservationsList(myReservations);

                // Ask if user wants to see details of a specific reservation
                String viewDetails = userInterface.getStringInput("\nView details of a specific reservation? (y/n): ");
                if (viewDetails.toLowerCase().equals("y")) {
                    int reservationId = userInterface.getIntInput("Enter reservation ID: ");
                    Reservation selectedReservation = findReservationById(myReservations, reservationId);

                    if (selectedReservation != null) {
                        userInterface.displayReservationInfo(selectedReservation);
                    } else {
                        userInterface.showError("Reservation not found in your reservations list.");
                    }
                }

            } else {
                userInterface.showMessage("You have no reservations yet.");
            }

        } catch (Exception e) {
            userInterface.showError("Error retrieving your reservations: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    public void cancelMyReservation() {
        if (currentOrganizer == null) {
            userInterface.showError("No organizer logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            // Show current reservations
            Reservation[] allReservations = reservationSystem.getReservations();
            Reservation[] myReservations = filterReservationsByOrganizer(allReservations, currentOrganizer.getName());

            if (myReservations.length == 0) {
                userInterface.showMessage("You have no reservations to cancel.");
                userInterface.waitForEnter();
                return;
            }

            userInterface.showMessage("Your current reservations:");
            userInterface.displayReservationsList(myReservations);

            int reservationId = userInterface.getIntInput("Enter the ID of the reservation to cancel: ");

            Reservation reservationToCancel = findReservationById(myReservations, reservationId);
            if (reservationToCancel == null) {
                userInterface.showError("Reservation not found or doesn't belong to you.");
                userInterface.waitForEnter();
                return;
            }

            // Confirm cancellation
            String confirm = userInterface.getStringInput("Are you sure you want to cancel this reservation? (y/n): ");
            if (!confirm.toLowerCase().equals("y")) {
                userInterface.showMessage("Cancellation aborted.");
                userInterface.waitForEnter();
                return;
            }

            // Update reservation status
            reservationToCancel.setStatus("cancelled");

            // Free up the hall
            if (reservationToCancel.getHall() != null) {
                reservationToCancel.getHall().setAvailable(true);
            }

            // Update event status
            if (reservationToCancel.getEvent() != null) {
                reservationToCancel.getEvent().setAssignedHall(null);
            }

            // Update in system
            reservationSystem.updateReservation(reservationToCancel);

            userInterface.showSuccess("Reservation cancelled successfully!");
            userInterface.showMessage("Hall has been made available for other events.");

        } catch (Exception e) {
            userInterface.showError("Error cancelling reservation: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    public void updateMyProfile() {
        if (currentOrganizer == null) {
            userInterface.showError("No organizer logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("Current profile information:");
            userInterface.showMessage("Name: " + currentOrganizer.getName());
            userInterface.showMessage("Email: " + currentOrganizer.getEmail());
            userInterface.showMessage("Phone: " + currentOrganizer.getPhone());
            userInterface.showMessage("Company: " + currentOrganizer.getCompanyName());

            userInterface.showMessage("\nWhat would you like to update?");
            System.out.println("1. Email");
            System.out.println("2. Phone");
            System.out.println("3. Company Name");
            System.out.println("4. Cancel");

            int choice = userInterface.getIntInput("Select option (1-4): ");

            switch (choice) {
                case 1:
                    String newEmail = userInterface.getStringInput("Enter new email: ");
                    currentOrganizer.setEmail(newEmail);
                    userInterface.showSuccess("Email updated successfully!");
                    break;

                case 2:
                    String newPhone = userInterface.getStringInput("Enter new phone: ");
                    currentOrganizer.setPhone(newPhone);
                    userInterface.showSuccess("Phone updated successfully!");
                    break;

                case 3:
                    String newCompany = userInterface.getStringInput("Enter new company name: ");
                    currentOrganizer.setCompanyName(newCompany);
                    userInterface.showSuccess("Company name updated successfully!");
                    break;

                case 4:
                    userInterface.showMessage("Profile update cancelled.");
                    break;

                default:
                    userInterface.showError("Invalid option selected.");
                    break;
            }

            // Update in system
            if (choice >= 1 && choice <= 3) {
                reservationSystem.updateUser(currentOrganizer);
            }

        } catch (Exception e) {
            userInterface.showError("Error updating profile: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    private boolean validateEventData(Event event) {
        if (event == null) return false;

        // Check required fields
        if (event.getName() == null || event.getName().trim().isEmpty()) {
            userInterface.showError("Event name is required.");
            return false;
        }

        if (event.getEventType() == null || event.getEventType().trim().isEmpty()) {
            userInterface.showError("Event type is required.");
            return false;
        }

        if (event.getDate() == null || event.getDate().trim().isEmpty()) {
            userInterface.showError("Event date is required.");
            return false;
        }

        if (event.getSchedule() == null || event.getSchedule().trim().isEmpty()) {
            userInterface.showError("Event schedule is required.");
            return false;
        }

        if (event.getAttendees() <= 0) {
            userInterface.showError("Number of attendees must be greater than 0.");
            return false;
        }

        return true;
    }

    private Hall[] findAvailableHalls(String eventType, int capacity) {
        Hall[] allHalls = reservationSystem.getHalls();
        Hall[] suitableHalls = new Hall[reservationSystem.getCurrentHallsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentHallsCount(); i++) {
            Hall hall = allHalls[i];
            if (hall != null && hall.isAvailable() && hall.getCapacity() >= capacity) {
                // Check if hall allows this event type
                if (isEventTypeAllowed(hall, eventType)) {
                    suitableHalls[count++] = hall;
                }
            }
        }

        // Create result array with actual size
        Hall[] result = new Hall[count];
        for (int i = 0; i < count; i++) {
            result[i] = suitableHalls[i];
        }

        return result;
    }

    private boolean isEventTypeAllowed(Hall hall, String eventType) {
        String[] allowedTypes = hall.getAllowedEventTypes();
        if (allowedTypes == null) return false;

        for (String allowedType : allowedTypes) {
            if (allowedType.equalsIgnoreCase(eventType)) {
                return true;
            }
        }

        return false;
    }

    private void addEventToWaitingList(Event event) {
        WaitingList waitingList = reservationSystem.getWaitingList();
        if (waitingList != null && !waitingList.isFull()) {
            Event[] pendingEvents = waitingList.getPendingEvents();

            // Find first available slot
            for (int i = 0; i < waitingList.getMaxCapacity(); i++) {
                if (pendingEvents[i] == null) {
                    pendingEvents[i] = event;
                    waitingList.setCurrentSize(waitingList.getCurrentSize() + 1);
                    break;
                }
            }
        }
    }

    private Event[] filterEventsByOrganizer(Event[] allEvents, String organizerName) {
        Event[] filteredEvents = new Event[reservationSystem.getCurrentEventsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentEventsCount(); i++) {
            Event event = allEvents[i];
            if (event != null && organizerName.equals(event.getOrganizer())) {
                filteredEvents[count++] = event;
            }
        }

        // Create result array with actual size
        Event[] result = new Event[count];
        for (int i = 0; i < count; i++) {
            result[i] = filteredEvents[i];
        }

        return result;
    }

    private Reservation[] filterReservationsByOrganizer(Reservation[] allReservations, String organizerName) {
        Reservation[] filteredReservations = new Reservation[reservationSystem.getCurrentReservationsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
            Reservation reservation = allReservations[i];
            if (reservation != null && reservation.getEvent() != null &&
                    organizerName.equals(reservation.getEvent().getOrganizer())) {
                filteredReservations[count++] = reservation;
            }
        }

        // Create result array with actual size
        Reservation[] result = new Reservation[count];
        for (int i = 0; i < count; i++) {
            result[i] = filteredReservations[i];
        }

        return result;
    }

    private Event findEventById(Event[] events, int id) {
        for (Event event : events) {
            if (event != null && event.getId() == id) {
                return event;
            }
        }
        return null;
    }

    private Reservation findReservationById(Reservation[] reservations, int id) {
        for (Reservation reservation : reservations) {
            if (reservation != null && reservation.getReservationId() == id) {
                return reservation;
            }
        }
        return null;
    }
}