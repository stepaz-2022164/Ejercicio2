package Controller;

import Model.*;
import View.UserInterface;

public class EmployeeController {
    // System components
    private ReservationSystem reservationSystem;
    private UserInterface userInterface;
    private Employee currentEmployee;

    // Business rule constants
    private static final double DEPOSIT_PERCENTAGE = 0.30; // 30% deposit required
    private static final int MINIMUM_ADVANCE_DAYS = 7; // Minimum days in advance for booking

    /**
     * Constructor to initialize EmployeeController
     * @param reservationSystem The main system data repository
     * @param userInterface The user interface handler
     */
    public EmployeeController(ReservationSystem reservationSystem, UserInterface userInterface) {
        this.reservationSystem = reservationSystem;
        this.userInterface = userInterface;
        this.currentEmployee = null;
    }

    /**
     * Set the current employee for the session
     * @param employee The employee to set as current
     */
    public void setCurrentEmployee(Employee employee) {
        this.currentEmployee = employee;
    }

    /**
     * Assign a hall to an event
     * Implements business rules and validates assignment
     */
    public void assignHallToEvent() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("Hall Assignment Process");

            // Show pending events (events without assigned halls)
            Event[] pendingEvents = getPendingEvents();
            if (pendingEvents.length == 0) {
                userInterface.showMessage("No pending events found.");
                userInterface.waitForEnter();
                return;
            }

            userInterface.showMessage("Pending Events:");
            userInterface.displayEventsList(pendingEvents);

            int eventId = userInterface.getIntInput("Enter Event ID to assign hall: ");
            Event selectedEvent = findEventById(pendingEvents, eventId);

            if (selectedEvent == null) {
                userInterface.showError("Event not found in pending list.");
                userInterface.waitForEnter();
                return;
            }

            // Show available halls for this event
            Hall[] suitableHalls = findSuitableHalls(selectedEvent);
            if (suitableHalls.length == 0) {
                userInterface.showMessage("No suitable halls available for this event.");
                userInterface.showMessage("Event has been added to waiting list.");
                addEventToWaitingList(selectedEvent);
                userInterface.waitForEnter();
                return;
            }

            userInterface.showMessage("Suitable Halls for Event:");
            userInterface.displayHallsList(suitableHalls);

            int hallNumber = userInterface.getIntInput("Enter Hall Number to assign: ");
            Hall selectedHall = findHallByNumber(suitableHalls, hallNumber);

            if (selectedHall == null) {
                userInterface.showError("Hall not found in suitable halls list.");
                userInterface.waitForEnter();
                return;
            }

            // Validate business rules
            if (!validateBusinessRules(selectedEvent, selectedHall)) {
                userInterface.showError("Business rule validation failed.");
                userInterface.waitForEnter();
                return;
            }

            // Calculate costs
            double totalCost = calculateEventCost(selectedEvent, selectedHall);
            double depositRequired = totalCost * DEPOSIT_PERCENTAGE;

            userInterface.showMessage("Assignment Summary:");
            userInterface.showMessage("Event: " + selectedEvent.getName());
            userInterface.showMessage("Hall: #" + selectedHall.getNumber());
            userInterface.showMessage("Total Cost: $" + String.format("%.2f", totalCost));
            userInterface.showMessage("Deposit Required: $" + String.format("%.2f", depositRequired));

            String confirm = userInterface.getStringInput("Confirm assignment? (y/n): ");
            if (!confirm.toLowerCase().equals("y")) {
                userInterface.showMessage("Assignment cancelled.");
                userInterface.waitForEnter();
                return;
            }

            // Create reservation
            int reservationId = generateReservationId();
            Reservation newReservation = new Reservation(reservationId, selectedEvent, selectedHall,
                    getCurrentDate());
            newReservation.setTotalCost(totalCost);
            newReservation.setStatus("pending"); // Start as pending until deposit is paid

            // Update event and hall
            selectedEvent.setAssignedHall(selectedHall);
            selectedHall.setAvailable(false);

            // Add reservation to system
            if (reservationSystem.addReservation(newReservation)) {
                userInterface.showSuccess("Hall assigned successfully!");
                userInterface.showMessage("Reservation ID: " + reservationId);
                userInterface.showMessage("Deposit payment required to complete booking.");
            } else {
                userInterface.showError("Failed to create reservation.");
            }

        } catch (Exception e) {
            userInterface.showError("Error assigning hall: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * Manage the waiting list
     * Process events in waiting list and assign halls when available
     */
    public void manageWaitingList() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            WaitingList waitingList = reservationSystem.getWaitingList();

            userInterface.showMessage("Waiting List Management");
            userInterface.showMessage(waitingList.toString());

            if (waitingList.isEmpty()) {
                userInterface.showMessage("No events in waiting list.");
                userInterface.waitForEnter();
                return;
            }

            userInterface.showMessage("\nWaiting List Options:");
            System.out.println("1. Process next event in queue");
            System.out.println("2. Process all waiting events");
            System.out.println("3. Remove event from waiting list");
            System.out.println("4. Back to main menu");

            int choice = userInterface.getIntInput("Select option (1-4): ");

            switch (choice) {
                case 1:
                    processNextWaitingEvent();
                    break;
                case 2:
                    processAllWaitingEvents();
                    break;
                case 3:
                    removeEventFromWaitingList();
                    break;
                case 4:
                    return;
                default:
                    userInterface.showError("Invalid option selected.");
            }

        } catch (Exception e) {
            userInterface.showError("Error managing waiting list: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * View all reservations in the system
     */
    public void viewAllReservations() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("All System Reservations");

            Reservation[] allReservations = reservationSystem.getReservations();

            if (reservationSystem.getCurrentReservationsCount() == 0) {
                userInterface.showMessage("No reservations found.");
            } else {
                userInterface.displayReservationsList(allReservations);

                // Filter options
                userInterface.showMessage("\nFilter Options:");
                System.out.println("1. View by status");
                System.out.println("2. View by date");
                System.out.println("3. View details of specific reservation");
                System.out.println("4. Back to main menu");

                int choice = userInterface.getIntInput("Select option (1-4): ");

                switch (choice) {
                    case 1:
                        filterReservationsByStatus();
                        break;
                    case 2:
                        filterReservationsByDate();
                        break;
                    case 3:
                        viewReservationDetails();
                        break;
                    case 4:
                        return;
                }
            }

        } catch (Exception e) {
            userInterface.showError("Error viewing reservations: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * Process payments for reservations
     * Handle deposit payments and full payments
     */
    public void processPayments() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("Payment Processing");

            // Show reservations with pending payments
            Reservation[] pendingPayments = getReservationsWithPendingPayments();

            if (pendingPayments.length == 0) {
                userInterface.showMessage("No pending payments found.");
                userInterface.waitForEnter();
                return;
            }

            userInterface.showMessage("Reservations with Pending Payments:");
            userInterface.displayReservationsList(pendingPayments);

            int reservationId = userInterface.getIntInput("Enter Reservation ID to process payment: ");
            Reservation selectedReservation = findReservationById(pendingPayments, reservationId);

            if (selectedReservation == null) {
                userInterface.showError("Reservation not found.");
                userInterface.waitForEnter();
                return;
            }

            // Show payment details
            double totalCost = selectedReservation.getTotalCost();
            double depositRequired = totalCost * DEPOSIT_PERCENTAGE;
            boolean depositPaid = selectedReservation.getEvent().isDepositPaid();

            userInterface.showMessage("Payment Details:");
            userInterface.showMessage("Reservation ID: " + reservationId);
            userInterface.showMessage("Total Cost: $" + String.format("%.2f", totalCost));
            userInterface.showMessage("Deposit Required: $" + String.format("%.2f", depositRequired));
            userInterface.showMessage("Deposit Status: " + (depositPaid ? "PAID" : "PENDING"));

            if (!depositPaid) {
                String processDeposit = userInterface.getStringInput("Process deposit payment? (y/n): ");
                if (processDeposit.toLowerCase().equals("y")) {
                    selectedReservation.getEvent().setDepositPaid(true);
                    selectedReservation.setStatus("confirmed");
                    reservationSystem.updateReservation(selectedReservation);
                    reservationSystem.updateEvent(selectedReservation.getEvent());

                    userInterface.showSuccess("Deposit payment processed successfully!");
                    userInterface.showMessage("Reservation is now confirmed.");
                }
            } else {
                // Process final payment
                double remainingBalance = totalCost - depositRequired;
                userInterface.showMessage("Remaining Balance: $" + String.format("%.2f", remainingBalance));

                String processFinalPayment = userInterface.getStringInput("Process final payment? (y/n): ");
                if (processFinalPayment.toLowerCase().equals("y")) {
                    selectedReservation.setStatus("paid");
                    reservationSystem.updateReservation(selectedReservation);

                    userInterface.showSuccess("Final payment processed successfully!");
                    userInterface.showMessage("Reservation payment is now complete.");
                } else {
                    userInterface.showMessage("Deposit already paid. Reservation is confirmed.");
                }
            }

        } catch (Exception e) {
            userInterface.showError("Error processing payments: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * Generate statistics and reports
     */
    public void generateStatistics() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("System Statistics and Reports");

            userInterface.showMessage("\nAvailable Reports:");
            System.out.println("1. Monthly Events Summary");
            System.out.println("2. Monthly Revenue Report");
            System.out.println("3. Hall Utilization Report");
            System.out.println("4. Event Types Analysis");
            System.out.println("5. Back to main menu");

            int choice = userInterface.getIntInput("Select report (1-5): ");

            switch (choice) {
                case 1:
                    generateMonthlyEventsSummary();
                    break;
                case 2:
                    generateMonthlyRevenueReport();
                    break;
                case 3:
                    generateHallUtilizationReport();
                    break;
                case 4:
                    generateEventTypesAnalysis();
                    break;
                case 5:
                    return;
                default:
                    userInterface.showError("Invalid option selected.");
            }

        } catch (Exception e) {
            userInterface.showError("Error generating statistics: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * Manage halls in the system
     */
    public void manageHalls() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("Hall Management");

            userInterface.showMessage("\nHall Management Options:");
            System.out.println("1. View all halls");
            System.out.println("2. Add new hall");
            System.out.println("3. Update hall information");
            System.out.println("4. Remove hall");
            System.out.println("5. Back to main menu");

            int choice = userInterface.getIntInput("Select option (1-5): ");

            switch (choice) {
                case 1:
                    viewAllHalls();
                    break;
                case 2:
                    addNewHall();
                    break;
                case 3:
                    updateHallInformation();
                    break;
                case 4:
                    removeHall();
                    break;
                case 5:
                    return;
                default:
                    userInterface.showError("Invalid option selected.");
            }

        } catch (Exception e) {
            userInterface.showError("Error managing halls: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * Manage users in the system
     */
    public void manageUsers() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("User Management");

            userInterface.showMessage("\nUser Management Options:");
            System.out.println("1. View all users");
            System.out.println("2. Add new user");
            System.out.println("3. Update user information");
            System.out.println("4. Remove user");
            System.out.println("5. Back to main menu");

            int choice = userInterface.getIntInput("Select option (1-5): ");

            switch (choice) {
                case 1:
                    viewAllUsers();
                    break;
                case 2:
                    addNewUser();
                    break;
                case 3:
                    updateUserInformation();
                    break;
                case 4:
                    removeUser();
                    break;
                case 5:
                    return;
                default:
                    userInterface.showError("Invalid option selected.");
            }

        } catch (Exception e) {
            userInterface.showError("Error managing users: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    /**
     * View comprehensive system reports
     */
    public void viewSystemReports() {
        if (currentEmployee == null) {
            userInterface.showError("No employee logged in.");
            userInterface.waitForEnter();
            return;
        }

        try {
            userInterface.showMessage("System Reports Dashboard");

            // System overview
            userInterface.showMessage("\n╔══════════════════════════════════════╗");
            userInterface.showMessage("║          SYSTEM OVERVIEW             ║");
            userInterface.showMessage("╠══════════════════════════════════════╣");
            userInterface.showMessage("║  Total Halls: " + String.format("%-23d", reservationSystem.getCurrentHallsCount()) + "║");
            userInterface.showMessage("║  Total Events: " + String.format("%-22d", reservationSystem.getCurrentEventsCount()) + "║");
            userInterface.showMessage("║  Total Users: " + String.format("%-23d", reservationSystem.getCurrentUsersCount()) + "║");
            userInterface.showMessage("║  Total Reservations: " + String.format("%-15d", reservationSystem.getCurrentReservationsCount()) + "║");
            userInterface.showMessage("║  Waiting List Size: " + String.format("%-16d", reservationSystem.getWaitingList().getCurrentSize()) + "║");
            userInterface.showMessage("╚══════════════════════════════════════╝");

            // Quick statistics
            double totalRevenue = calculateTotalRevenue();
            int confirmedReservations = getConfirmedReservationsCount();
            int availableHalls = getAvailableHallsCount();

            userInterface.showMessage("\n╔══════════════════════════════════════╗");
            userInterface.showMessage("║         QUICK STATISTICS             ║");
            userInterface.showMessage("╠══════════════════════════════════════╣");
            userInterface.showMessage("║  Total Revenue: $" + String.format("%-19.2f", totalRevenue) + "║");
            userInterface.showMessage("║  Confirmed Reservations: " + String.format("%-11d", confirmedReservations) + "║");
            userInterface.showMessage("║  Available Halls: " + String.format("%-18d", availableHalls) + "║");
            userInterface.showMessage("║  Occupancy Rate: " + String.format("%-17.1f", calculateOccupancyRate()) + "%║");
            userInterface.showMessage("╚══════════════════════════════════════╝");

        } catch (Exception e) {
            userInterface.showError("Error viewing system reports: " + e.getMessage());
        }

        userInterface.waitForEnter();
    }

    // Private helper methods

    /**
     * Validate business rules for event-hall assignment
     * @param event The event to validate
     * @param hall The hall to validate
     * @return true if all business rules pass, false otherwise
     */
    private boolean validateBusinessRules(Event event, Hall hall) {
        // Rule 1: Hall capacity must accommodate attendees
        if (hall.getCapacity() < event.getAttendees()) {
            userInterface.showError("RULE VIOLATION: Hall capacity (" + hall.getCapacity() +
                    ") is insufficient for attendees (" + event.getAttendees() + ")");
            return false;
        }

        // Rule 2: Event type must be allowed in hall
        if (!isEventTypeAllowed(hall, event.getEventType())) {
            userInterface.showError("RULE VIOLATION: Event type '" + event.getEventType() +
                    "' is not allowed in this hall");
            return false;
        }

        // Rule 3: Hall must be available
        if (!hall.isAvailable()) {
            userInterface.showError("RULE VIOLATION: Hall is not available for booking");
            return false;
        }

        userInterface.showSuccess("All business rules validated successfully!");
        return true;
    }

    /**
     * Calculate total cost for an event in a specific hall
     * @param event The event
     * @param hall The hall
     * @return Total cost for the event
     */
    private double calculateEventCost(Event event, Hall hall) {
        // For simplicity, assume 4-hour standard event duration
        // In real system, this would be calculated from schedule
        double hours = 4.0;
        return hall.getHourlyRate() * hours;
    }

    /**
     * Generate unique reservation ID
     * @return New unique reservation ID
     */
    private int generateReservationId() {
        return (int)(System.currentTimeMillis() % 100000);
    }

    /**
     * Get current date as string (simplified)
     * @return Current date string
     */
    private String getCurrentDate() {
        return "2025-01-25"; // Simplified for demo
    }

    /**
     * Get events that don't have assigned halls
     * @return Array of pending events
     */
    private Event[] getPendingEvents() {
        Event[] allEvents = reservationSystem.getEvents();
        Event[] pendingEvents = new Event[reservationSystem.getCurrentEventsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentEventsCount(); i++) {
            Event event = allEvents[i];
            if (event != null && event.getAssignedHall() == null) {
                pendingEvents[count++] = event;
            }
        }

        // Return sized array
        Event[] result = new Event[count];
        System.arraycopy(pendingEvents, 0, result, 0, count);
        return result;
    }

    /**
     * Find suitable halls for an event
     * @param event The event to find halls for
     * @return Array of suitable halls
     */
    private Hall[] findSuitableHalls(Event event) {
        Hall[] allHalls = reservationSystem.getHalls();
        Hall[] suitableHalls = new Hall[reservationSystem.getCurrentHallsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentHallsCount(); i++) {
            Hall hall = allHalls[i];
            if (hall != null && hall.isAvailable() &&
                    hall.getCapacity() >= event.getAttendees() &&
                    isEventTypeAllowed(hall, event.getEventType())) {
                suitableHalls[count++] = hall;
            }
        }

        // Return sized array
        Hall[] result = new Hall[count];
        System.arraycopy(suitableHalls, 0, result, 0, count);
        return result;
    }

    /**
     * Check if event type is allowed in hall
     * @param hall The hall to check
     * @param eventType The event type
     * @return true if allowed, false otherwise
     */
    private boolean isEventTypeAllowed(Hall hall, String eventType) {
        String[] allowedTypes = hall.getAllowedEventTypes();
        if (allowedTypes == null) return false;

        for (String type : allowedTypes) {
            if (type.equalsIgnoreCase(eventType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Add event to waiting list
     * @param event Event to add
     */
    private void addEventToWaitingList(Event event) {
        WaitingList waitingList = reservationSystem.getWaitingList();
        if (!waitingList.isFull()) {
            Event[] pendingEvents = waitingList.getPendingEvents();
            for (int i = 0; i < waitingList.getMaxCapacity(); i++) {
                if (pendingEvents[i] == null) {
                    pendingEvents[i] = event;
                    waitingList.setCurrentSize(waitingList.getCurrentSize() + 1);
                    break;
                }
            }
        }
    }

    /**
     * Process next event in waiting list
     */
    private void processNextWaitingEvent() {
        WaitingList waitingList = reservationSystem.getWaitingList();
        Event[] pendingEvents = waitingList.getPendingEvents();

        for (int i = 0; i < waitingList.getCurrentSize(); i++) {
            if (pendingEvents[i] != null) {
                Event event = pendingEvents[i];
                Hall[] suitableHalls = findSuitableHalls(event);

                if (suitableHalls.length > 0) {
                    userInterface.showMessage("Processing event: " + event.getName());
                    userInterface.showMessage("Suitable halls found:");
                    userInterface.displayHallsList(suitableHalls);

                    // Remove from waiting list
                    pendingEvents[i] = null;
                    waitingList.setCurrentSize(waitingList.getCurrentSize() - 1);

                    userInterface.showMessage("Event removed from waiting list. Please assign a hall manually.");
                    return;
                }
            }
        }

        userInterface.showMessage("No events in waiting list can be processed at this time.");
    }

    /**
     * Process all events in waiting list
     */
    private void processAllWaitingEvents() {
        WaitingList waitingList = reservationSystem.getWaitingList();
        int processedCount = 0;

        for (int i = 0; i < waitingList.getMaxCapacity(); i++) {
            Event event = waitingList.getPendingEvents()[i];
            if (event != null) {
                Hall[] suitableHalls = findSuitableHalls(event);
                if (suitableHalls.length > 0) {
                    processedCount++;
                }
            }
        }

        userInterface.showMessage("Processing completed.");
        userInterface.showMessage("Events that can be processed: " + processedCount);
    }

    /**
     * Remove event from waiting list
     */
    private void removeEventFromWaitingList() {
        WaitingList waitingList = reservationSystem.getWaitingList();
        Event[] pendingEvents = waitingList.getPendingEvents();

        // Show current waiting list
        userInterface.showMessage("Current waiting list events:");
        for (int i = 0; i < waitingList.getCurrentSize(); i++) {
            if (pendingEvents[i] != null) {
                userInterface.showMessage((i + 1) + ". " + pendingEvents[i].getName() +
                        " (ID: " + pendingEvents[i].getId() + ")");
            }
        }

        int eventId = userInterface.getIntInput("Enter Event ID to remove: ");

        for (int i = 0; i < waitingList.getMaxCapacity(); i++) {
            if (pendingEvents[i] != null && pendingEvents[i].getId() == eventId) {
                pendingEvents[i] = null;
                waitingList.setCurrentSize(waitingList.getCurrentSize() - 1);
                userInterface.showSuccess("Event removed from waiting list.");
                return;
            }
        }

        userInterface.showError("Event not found in waiting list.");
    }

    /**
     * Get reservations with pending payments
     * @return Array of reservations with pending payments
     */
    private Reservation[] getReservationsWithPendingPayments() {
        Reservation[] allReservations = reservationSystem.getReservations();
        Reservation[] pendingPayments = new Reservation[reservationSystem.getCurrentReservationsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
            Reservation reservation = allReservations[i];
            if (reservation != null && reservation.getEvent() != null &&
                    (!reservation.getEvent().isDepositPaid() || "confirmed".equals(reservation.getStatus()))) {
                pendingPayments[count++] = reservation;
            }
        }

        // Return sized array
        Reservation[] result = new Reservation[count];
        System.arraycopy(pendingPayments, 0, result, 0, count);
        return result;
    }

    // Statistics helper methods

    /**
     * Generate monthly events summary
     */
    private void generateMonthlyEventsSummary() {
        userInterface.showMessage("Monthly Events Summary Report");
        userInterface.showMessage("Total Events This Month: " + reservationSystem.getCurrentEventsCount());

        // Count by event type
        String[] eventTypes = {"wedding", "corporate", "conference", "VIP", "birthday"};
        for (String type : eventTypes) {
            int count = countEventsByType(type);
            userInterface.showMessage("  " + type + ": " + count + " events");
        }
    }

    /**
     * Generate monthly revenue report
     */
    private void generateMonthlyRevenueReport() {
        double totalRevenue = calculateTotalRevenue();
        userInterface.showMessage("Monthly Revenue Report");
        userInterface.showMessage("Total Revenue: $" + String.format("%.2f", totalRevenue));
        userInterface.showMessage("Average per Event: $" + String.format("%.2f",
                totalRevenue / Math.max(1, reservationSystem.getCurrentReservationsCount())));
    }

    /**
     * Generate hall utilization report
     */
    private void generateHallUtilizationReport() {
        userInterface.showMessage("Hall Utilization Report");
        Hall[] halls = reservationSystem.getHalls();

        for (int i = 0; i < reservationSystem.getCurrentHallsCount(); i++) {
            if (halls[i] != null) {
                String status = halls[i].isAvailable() ? "Available" : "Occupied";
                userInterface.showMessage("Hall #" + halls[i].getNumber() + ": " + status);
            }
        }

        userInterface.showMessage("Overall Occupancy Rate: " +
                String.format("%.1f", calculateOccupancyRate()) + "%");
    }

    /**
     * Generate event types analysis
     */
    private void generateEventTypesAnalysis() {
        userInterface.showMessage("Event Types Analysis");
        String[] eventTypes = {"wedding", "corporate", "conference", "VIP", "birthday"};

        int totalEvents = reservationSystem.getCurrentEventsCount();
        for (String type : eventTypes) {
            int count = countEventsByType(type);
            double percentage = totalEvents > 0 ? (count * 100.0 / totalEvents) : 0;
            userInterface.showMessage(type + ": " + count + " events (" +
                    String.format("%.1f", percentage) + "%)");
        }
    }

    /**
     * Calculate total revenue from all reservations
     * @return Total revenue
     */
    private double calculateTotalRevenue() {
        double total = 0.0;
        Reservation[] reservations = reservationSystem.getReservations();

        for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
            if (reservations[i] != null) {
                total += reservations[i].getTotalCost();
            }
        }

        return total;
    }

    /**
     * Count events by type
     * @param eventType Type to count
     * @return Count of events of specified type
     */
    private int countEventsByType(String eventType) {
        int count = 0;
        Event[] events = reservationSystem.getEvents();

        for (int i = 0; i < reservationSystem.getCurrentEventsCount(); i++) {
            if (events[i] != null && eventType.equalsIgnoreCase(events[i].getEventType())) {
                count++;
            }
        }

        return count;
    }

    /**
     * Get count of confirmed reservations
     * @return Number of confirmed reservations
     */
    private int getConfirmedReservationsCount() {
        int count = 0;
        Reservation[] reservations = reservationSystem.getReservations();

        for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
            if (reservations[i] != null && "confirmed".equals(reservations[i].getStatus())) {
                count++;
            }
        }

        return count;
    }

    /**
     * Get count of available halls
     * @return Number of available halls
     */
    private int getAvailableHallsCount() {
        int count = 0;
        Hall[] halls = reservationSystem.getHalls();

        for (int i = 0; i < reservationSystem.getCurrentHallsCount(); i++) {
            if (halls[i] != null && halls[i].isAvailable()) {
                count++;
            }
        }

        return count;
    }

    /**
     * Calculate hall occupancy rate
     * @return Occupancy rate as percentage
     */
    private double calculateOccupancyRate() {
        int totalHalls = reservationSystem.getCurrentHallsCount();
        int occupiedHalls = totalHalls - getAvailableHallsCount();

        return totalHalls > 0 ? (occupiedHalls * 100.0 / totalHalls) : 0.0;
    }

    // Utility methods for finding objects

    /**
     * Find event by ID
     * @param events Array to search
     * @param id ID to find
     * @return Event if found, null otherwise
     */
    private Event findEventById(Event[] events, int id) {
        for (Event event : events) {
            if (event != null && event.getId() == id) {
                return event;
            }
        }
        return null;
    }

    /**
     * Find hall by number
     * @param halls Array to search
     * @param number Hall number to find
     * @return Hall if found, null otherwise
     */
    private Hall findHallByNumber(Hall[] halls, int number) {
        for (Hall hall : halls) {
            if (hall != null && hall.getNumber() == number) {
                return hall;
            }
        }
        return null;
    }

    /**
     * Find reservation by ID
     * @param reservations Array to search
     * @param id ID to find
     * @return Reservation if found, null otherwise
     */
    private Reservation findReservationById(Reservation[] reservations, int id) {
        for (Reservation reservation : reservations) {
            if (reservation != null && reservation.getReservationId() == id) {
                return reservation;
            }
        }
        return null;
    }

    // Additional management methods (simplified implementations)

    /**
     * Filter reservations by status
     */
    private void filterReservationsByStatus() {
        String status = userInterface.getStringInput("Enter status to filter (pending, confirmed, cancelled, paid): ");
        Reservation[] allReservations = reservationSystem.getReservations();
        Reservation[] filteredReservations = new Reservation[reservationSystem.getCurrentReservationsCount()];
        int count = 0;

        for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
            Reservation reservation = allReservations[i];
            if (reservation != null && status.equalsIgnoreCase(reservation.getStatus())) {
                filteredReservations[count++] = reservation;
            }
        }

        if (count == 0) {
            userInterface.showMessage("No reservations found with status: " + status);
        } else {
            userInterface.showMessage("Reservations with status '" + status + "':");
            Reservation[] result = new Reservation[count];
            System.arraycopy(filteredReservations, 0, result, 0, count);
            userInterface.displayReservationsList(result);
        }
    }

    /**
     * Filter reservations by date
     */
    private void filterReservationsByDate() {
        String date = userInterface.getStringInput("Enter date to filter (DD/MM/YYYY): ");
        userInterface.showMessage("Filtering by date: " + date);
        // Implementation would filter and display reservations by date
        // For now, just show message as full date filtering requires date parsing
        userInterface.showMessage("Date filtering functionality - Implementation requires date parsing logic");
    }

    /**
     * View detailed information about a specific reservation
     */
    private void viewReservationDetails() {
        int id = userInterface.getIntInput("Enter reservation ID: ");
        Reservation[] allReservations = reservationSystem.getReservations();
        Reservation reservation = findReservationById(allReservations, id);

        if (reservation != null) {
            userInterface.showMessage("\n╔══════════════════════════════════════╗");
            userInterface.showMessage("║         RESERVATION DETAILS          ║");
            userInterface.showMessage("╠══════════════════════════════════════╣");
            userInterface.showMessage("║  Reservation ID: " + String.format("%-19d", reservation.getReservationId()) + "║");
            userInterface.showMessage("║  Event: " + String.format("%-29s", reservation.getEvent().getName()) + "║");
            userInterface.showMessage("║  Hall: #" + String.format("%-28d", reservation.getHall().getNumber()) + "║");
            userInterface.showMessage("║  Status: " + String.format("%-27s", reservation.getStatus()) + "║");
            userInterface.showMessage("║  Total Cost: $" + String.format("%-21.2f", reservation.getTotalCost()) + "║");
            userInterface.showMessage("║  Date: " + String.format("%-29s", reservation.getReservationDate()) + "║");
            userInterface.showMessage("║  Deposit Paid: " + String.format("%-21s", reservation.getEvent().isDepositPaid() ? "Yes" : "No") + "║");
            userInterface.showMessage("╚══════════════════════════════════════╝");
        } else {
            userInterface.showError("Reservation not found.");
        }
    }

    /**
     * View all halls in the system
     */
    private void viewAllHalls() {
        Hall[] halls = reservationSystem.getHalls();
        if (reservationSystem.getCurrentHallsCount() == 0) {
            userInterface.showMessage("No halls found in the system.");
        } else {
            userInterface.showMessage("All System Halls:");
            userInterface.displayHallsList(halls);
        }
    }

    /**
     * Add a new hall to the system
     */
    private void addNewHall() {
        try {
            userInterface.showMessage("Adding New Hall");

            int hallNumber = userInterface.getIntInput("Enter hall number: ");

            // Check if hall number already exists
            Hall[] existingHalls = reservationSystem.getHalls();
            for (int i = 0; i < reservationSystem.getCurrentHallsCount(); i++) {
                if (existingHalls[i] != null && existingHalls[i].getNumber() == hallNumber) {
                    userInterface.showError("Hall number already exists.");
                    return;
                }
            }

            int capacity = userInterface.getIntInput("Enter hall capacity: ");
            double hourlyRate = userInterface.getDoubleInput("Enter hourly rate: $");

            userInterface.showMessage("Available event types: wedding, corporate, conference, VIP, birthday");
            String eventTypesInput = userInterface.getStringInput("Enter allowed event types (comma-separated): ");
            String[] allowedEventTypes = eventTypesInput.split(",");

            // Trim whitespace from event types
            for (int i = 0; i < allowedEventTypes.length; i++) {
                allowedEventTypes[i] = allowedEventTypes[i].trim();
            }

            Hall newHall = new Hall(hallNumber, capacity, hourlyRate, allowedEventTypes);
            newHall.setAvailable(true);

            if (reservationSystem.addHall(newHall)) {
                userInterface.showSuccess("Hall added successfully!");
                userInterface.showMessage("Hall #" + hallNumber + " with capacity " + capacity + " has been added.");
            } else {
                userInterface.showError("Failed to add hall. System may be full.");
            }

        } catch (Exception e) {
            userInterface.showError("Error adding hall: " + e.getMessage());
        }
    }

    /**
     * Update hall information
     */
    private void updateHallInformation() {
        try {
            int hallNumber = userInterface.getIntInput("Enter hall number to update: ");
            Hall[] halls = reservationSystem.getHalls();
            Hall hallToUpdate = findHallByNumber(halls, hallNumber);

            if (hallToUpdate == null) {
                userInterface.showError("Hall not found.");
                return;
            }

            userInterface.showMessage("Current Hall Information:");
            userInterface.showMessage("Number: " + hallToUpdate.getNumber());
            userInterface.showMessage("Capacity: " + hallToUpdate.getCapacity());
            userInterface.showMessage("Hourly Rate: $" + String.format("%.2f", hallToUpdate.getHourlyRate()));
            userInterface.showMessage("Available: " + (hallToUpdate.isAvailable() ? "Yes" : "No"));

            userInterface.showMessage("\nWhat would you like to update?");
            System.out.println("1. Capacity");
            System.out.println("2. Hourly Rate");
            System.out.println("3. Availability Status");
            System.out.println("4. Allowed Event Types");
            System.out.println("5. Cancel");

            int choice = userInterface.getIntInput("Select option (1-5): ");

            switch (choice) {
                case 1:
                    int newCapacity = userInterface.getIntInput("Enter new capacity: ");
                    hallToUpdate.setCapacity(newCapacity);
                    reservationSystem.updateHall(hallToUpdate);
                    userInterface.showSuccess("Capacity updated successfully!");
                    break;
                case 2:
                    double newRate = userInterface.getDoubleInput("Enter new hourly rate: $");
                    hallToUpdate.setHourlyRate(newRate);
                    reservationSystem.updateHall(hallToUpdate);
                    userInterface.showSuccess("Hourly rate updated successfully!");
                    break;
                case 3:
                    String availability = userInterface.getStringInput("Set availability (y/n): ");
                    hallToUpdate.setAvailable(availability.toLowerCase().equals("y"));
                    reservationSystem.updateHall(hallToUpdate);
                    userInterface.showSuccess("Availability status updated!");
                    break;
                case 4:
                    userInterface.showMessage("Current allowed types: " + String.join(", ", hallToUpdate.getAllowedEventTypes()));
                    String eventTypesInput = userInterface.getStringInput("Enter new allowed event types (comma-separated): ");
                    String[] newEventTypes = eventTypesInput.split(",");
                    for (int i = 0; i < newEventTypes.length; i++) {
                        newEventTypes[i] = newEventTypes[i].trim();
                    }
                    hallToUpdate.setAllowedEventTypes(newEventTypes);
                    reservationSystem.updateHall(hallToUpdate);
                    userInterface.showSuccess("Event types updated successfully!");
                    break;
                case 5:
                    userInterface.showMessage("Update cancelled.");
                    return;
                default:
                    userInterface.showError("Invalid option.");
            }

        } catch (Exception e) {
            userInterface.showError("Error updating hall: " + e.getMessage());
        }
    }

    /**
     * Remove a hall from the system
     */
    private void removeHall() {
        try {
            int hallNumber = userInterface.getIntInput("Enter hall number to remove: ");
            Hall[] halls = reservationSystem.getHalls();
            Hall hallToRemove = findHallByNumber(halls, hallNumber);

            if (hallToRemove == null) {
                userInterface.showError("Hall not found.");
                return;
            }

            // Check if hall has active reservations
            Reservation[] reservations = reservationSystem.getReservations();
            boolean hasActiveReservations = false;

            for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
                if (reservations[i] != null &&
                        reservations[i].getHall().getNumber() == hallNumber &&
                        !"cancelled".equals(reservations[i].getStatus())) {
                    hasActiveReservations = true;
                    break;
                }
            }

            if (hasActiveReservations) {
                userInterface.showError("Cannot remove hall with active reservations.");
                return;
            }

            userInterface.showMessage("Hall Information:");
            userInterface.showMessage("Number: " + hallToRemove.getNumber());
            userInterface.showMessage("Capacity: " + hallToRemove.getCapacity());
            //userInterface.showMessage("Location: " + hallToRemove.getLocation());

            String confirm = userInterface.getStringInput("Are you sure you want to remove this hall? (y/n): ");
            if (!confirm.toLowerCase().equals("y")) {
                userInterface.showMessage("Removal cancelled.");
                return;
            }

            if (reservationSystem.removeHall(hallNumber)) {
                userInterface.showSuccess("Hall removed successfully!");
            } else {
                userInterface.showError("Failed to remove hall.");
            }

        } catch (Exception e) {
            userInterface.showError("Error removing hall: " + e.getMessage());
        }
    }

    /**
     * View all users in the system
     */
    private void viewAllUsers() {
        User[] users = reservationSystem.getUsers();
        if (reservationSystem.getCurrentUsersCount() == 0) {
            userInterface.showMessage("No users found in the system.");
        } else {
            userInterface.showMessage("All System Users:");
            for (int i = 0; i < reservationSystem.getCurrentUsersCount(); i++) {
                if (users[i] != null) {
                    userInterface.showMessage("ID: " + users[i].getId() +
                            " | Name: " + users[i].getName() +
                            " | Email: " + users[i].getEmail() +
                            " | Phone: " + users[i].getPhone());
                }
            }
        }
    }

    /**
     * Add a new user to the system
     */
    private void addNewUser() {
        try {
            userInterface.showMessage("Adding New User");

            String userId = userInterface.getStringInput("Enter user ID: ");

            // Check if user ID already exists
            User[] existingUsers = reservationSystem.getUsers();
            for (int i = 0; i < reservationSystem.getCurrentUsersCount(); i++) {
                if (existingUsers[i] != null && existingUsers[i].getId().equals(userId)) {
                    userInterface.showError("User ID already exists.");
                    return;
                }
            }

            String name = userInterface.getStringInput("Enter user name: ");
            String email = userInterface.getStringInput("Enter user email: ");
            String phone = userInterface.getStringInput("Enter user phone: ");

            userInterface.showMessage("Select user type:");
            System.out.println("1. Employee");
            System.out.println("2. Client (Note: Client class needs to be implemented)");

            int userType = userInterface.getIntInput("Enter choice (1-2): ");
            User newUser = null;

            switch (userType) {
                case 1:
                    // Create Employee
                    String employeeCode = userInterface.getStringInput("Enter employee code: ");
                    String department = userInterface.getStringInput("Enter department: ");
                    newUser = new Employee(name, userId, email, phone, employeeCode, department);
                    break;
                case 2:
                    // Create Client - This would require a Client class to be implemented
                    userInterface.showMessage("Client creation requires Client class implementation.");
                    userInterface.showMessage("For now, creating as Employee with 'Client' department.");
                    String clientCode = "CL" + userId;
                    newUser = new Employee(name, userId, email, phone, clientCode, "Client");
                    break;
                default:
                    userInterface.showError("Invalid user type selected.");
                    return;
            }

            if (newUser != null && reservationSystem.addUser(newUser)) {
                userInterface.showSuccess("User added successfully!");
                userInterface.showMessage("User '" + name + "' with ID '" + userId + "' has been added.");
            } else {
                userInterface.showError("Failed to add user. System may be full.");
            }

        } catch (Exception e) {
            userInterface.showError("Error adding user: " + e.getMessage());
        }
    }

    /**
     * Update user information
     */
    private void updateUserInformation() {
        try {
            String userId = userInterface.getStringInput("Enter user ID to update: ");
            User[] users = reservationSystem.getUsers();
            User userToUpdate = null;

            for (int i = 0; i < reservationSystem.getCurrentUsersCount(); i++) {
                if (users[i] != null && users[i].getId().equals(userId)) {
                    userToUpdate = users[i];
                    break;
                }
            }

            if (userToUpdate == null) {
                userInterface.showError("User not found.");
                return;
            }

            userInterface.showMessage("Current User Information:");
            userInterface.showMessage("ID: " + userToUpdate.getId());
            userInterface.showMessage("Name: " + userToUpdate.getName());
            userInterface.showMessage("Email: " + userToUpdate.getEmail());
            userInterface.showMessage("Phone: " + userToUpdate.getPhone());
            userInterface.showMessage("Role: " + userToUpdate.getRole());

            userInterface.showMessage("\nWhat would you like to update?");
            System.out.println("1. Name");
            System.out.println("2. Email");
            System.out.println("3. Phone");
            System.out.println("4. Cancel");

            int choice = userInterface.getIntInput("Select option (1-4): ");

            switch (choice) {
                case 1:
                    String newName = userInterface.getStringInput("Enter new name: ");
                    userToUpdate.setName(newName);
                    userInterface.showSuccess("Name updated successfully!");
                    break;
                case 2:
                    String newEmail = userInterface.getStringInput("Enter new email: ");
                    userToUpdate.setEmail(newEmail);
                    userInterface.showSuccess("Email updated successfully!");
                    break;
                case 3:
                    String newPhone = userInterface.getStringInput("Enter new phone: ");
                    userToUpdate.setPhone(newPhone);
                    userInterface.showSuccess("Phone updated successfully!");
                    break;
                case 4:
                    userInterface.showMessage("Update cancelled.");
                    return;
                default:
                    userInterface.showError("Invalid option.");
            }

        } catch (Exception e) {
            userInterface.showError("Error updating user: " + e.getMessage());
        }
    }

    /**
     * Remove a user from the system
     */
    private void removeUser() {
        try {
            String userId = userInterface.getStringInput("Enter user ID to remove: ");
            User[] users = reservationSystem.getUsers();
            User userToRemove = null;

            for (int i = 0; i < reservationSystem.getCurrentUsersCount(); i++) {
                if (users[i] != null && users[i].getId().equals(userId)) {
                    userToRemove = users[i];
                    break;
                }
            }

            if (userToRemove == null) {
                userInterface.showError("User not found.");
                return;
            }

            // Check if user has active reservations
            Reservation[] reservations = reservationSystem.getReservations();
            boolean hasActiveReservations = false;

            for (int i = 0; i < reservationSystem.getCurrentReservationsCount(); i++) {
                if (reservations[i] != null &&
                        reservations[i].getEvent() != null &&
                        reservations[i].getEvent().getOrganizer() != null &&
                        reservations[i].getEvent().getOrganizer().equals(userId) &&
                        !"cancelled".equals(reservations[i].getStatus())) {
                    hasActiveReservations = true;
                    break;
                }
            }

            if (hasActiveReservations) {
                userInterface.showError("Cannot remove user with active reservations.");
                return;
            }

            userInterface.showMessage("User Information:");
            userInterface.showMessage("ID: " + userToRemove.getId());
            userInterface.showMessage("Name: " + userToRemove.getName());
            userInterface.showMessage("Email: " + userToRemove.getEmail());
            userInterface.showMessage("Role: " + userToRemove.getRole());

            String confirm = userInterface.getStringInput("Are you sure you want to remove this user? (y/n): ");
            if (!confirm.toLowerCase().equals("y")) {
                userInterface.showMessage("Removal cancelled.");
                return;
            }

            if (reservationSystem.removeUser(userId)) {
                userInterface.showSuccess("User removed successfully!");
            } else {
                userInterface.showError("Failed to remove user.");
            }

        } catch (Exception e) {
            userInterface.showError("Error removing user: " + e.getMessage());
        }
    }
}