package View;

import Model.*;

import java.util.Scanner;

public class UserInterface {
    private Scanner scanner;
    private User currentUser;

    public UserInterface() {
        this.scanner = new Scanner(System.in);
        this.currentUser = null;
    }

    public void showMainMenu() {
        clearScreen();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║        HALL RESERVATION SYSTEM       ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║                                      ║");
        System.out.println("║  1. Login as Organizer               ║");
        System.out.println("║  2. Login as Employee                ║");
        System.out.println("║  3. Exit System                      ║");
        System.out.println("║                                      ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("\nSelect an option: ");
    }

    public void showOrganizerMenu() {
        clearScreen();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║         ORGANIZER DASHBOARD          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Welcome, %-23s║\n", currentUser != null ? currentUser.getName() : "Guest");
        System.out.println("║                                      ║");
        System.out.println("║  1. Request Event Reservation       ║");
        System.out.println("║  2. Check Hall Availability         ║");
        System.out.println("║  3. View My Events                   ║");
        System.out.println("║  4. View My Reservations             ║");
        System.out.println("║  5. Cancel My Reservation           ║");
        System.out.println("║  6. Update My Profile                ║");
        System.out.println("║  7. Logout                           ║");
        System.out.println("║                                      ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("\nSelect an option: ");
    }

    public void showEmployeeMenu() {
        clearScreen();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║          EMPLOYEE DASHBOARD          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Welcome, %-23s║\n", currentUser != null ? currentUser.getName() : "Guest");
        System.out.println("║                                      ║");
        System.out.println("║  1. Assign Hall to Event            ║");
        System.out.println("║  2. Manage Waiting List              ║");
        System.out.println("║  3. View All Reservations           ║");
        System.out.println("║  4. Process Payments                 ║");
        System.out.println("║  5. Generate Statistics              ║");
        System.out.println("║  6. Manage Halls                     ║");
        System.out.println("║  7. Manage Users                     ║");
        System.out.println("║  8. View System Reports              ║");
        System.out.println("║  9. Logout                           ║");
        System.out.println("║                                      ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("\nSelect an option: ");
    }

    public void displayHallInfo(Hall hall) {
        if (hall == null) {
            showError("Hall information not available.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║            HALL DETAILS              ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Hall Number: %-23d║\n", hall.getNumber());
        System.out.printf("║  Capacity: %-26d║\n", hall.getCapacity());
        System.out.printf("║  Hourly Rate: $%-21.2f║\n", hall.getHourlyRate());
        System.out.printf("║  Status: %-28s║\n", hall.isAvailable() ? "Available" : "Occupied");
        System.out.println("║                                      ║");
        System.out.println("║  Allowed Event Types:                ║");

        String[] eventTypes = hall.getAllowedEventTypes();
        if (eventTypes != null) {
            for (String type : eventTypes) {
                System.out.printf("║    • %-31s║\n", type);
            }
        }
        System.out.println("╚══════════════════════════════════════╝");
    }

    public void displayEventInfo(Event event) {
        if (event == null) {
            showError("Event information not available.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║            EVENT DETAILS             ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Event ID: %-26d║\n", event.getId());
        System.out.printf("║  Name: %-31s║\n", event.getName());
        System.out.printf("║  Organizer: %-24s║\n", event.getOrganizer());
        System.out.printf("║  Type: %-31s║\n", event.getEventType());
        System.out.printf("║  Date: %-31s║\n", event.getDate());
        System.out.printf("║  Schedule: %-25s║\n", event.getSchedule());
        System.out.printf("║  Attendees: %-24d║\n", event.getAttendees());
        System.out.printf("║  Deposit: %-27s║\n", event.isDepositPaid() ? "Paid" : "Pending");

        if (event.getAssignedHall() != null) {
            System.out.printf("║  Assigned Hall: #%-19d║\n", event.getAssignedHall().getNumber());
        } else {
            System.out.println("║  Assigned Hall: Not assigned         ║");
        }
        System.out.println("╚══════════════════════════════════════╝");
    }

    public void displayReservationInfo(Reservation reservation) {
        if (reservation == null) {
            showError("Reservation information not available.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         RESERVATION DETAILS          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Reservation ID: %-19d║\n", reservation.getReservationId());
        System.out.printf("║  Status: %-28s║\n", reservation.getStatus().toUpperCase());
        System.out.printf("║  Reserved on: %-22s║\n", reservation.getReservationDate());
        System.out.printf("║  Total Cost: $%-21.2f║\n", reservation.getTotalCost());
        System.out.println("║                                      ║");

        if (reservation.getEvent() != null) {
            Event event = reservation.getEvent();
            System.out.println("║  EVENT INFORMATION:                  ║");
            System.out.printf("║    Name: %-28s║\n", event.getName());
            System.out.printf("║    Date: %-28s║\n", event.getDate());
            System.out.printf("║    Time: %-28s║\n", event.getSchedule());
        }

        if (reservation.getHall() != null) {
            Hall hall = reservation.getHall();
            System.out.println("║                                      ║");
            System.out.println("║  HALL INFORMATION:                   ║");
            System.out.printf("║    Hall #%-27d║\n", hall.getNumber());
            System.out.printf("║    Capacity: %-23d║\n", hall.getCapacity());
        }

        System.out.println("╚══════════════════════════════════════╝");
    }

    public void displayHallsList(Hall[] halls) {
        if (halls == null) {
            showError("No halls data available.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                HALLS LIST                               ║");
        System.out.println("╠═══════╦════════════╦═══════════╦════════════╦═══════════════════════════╣");
        System.out.println("║ Hall# ║ Capacity   ║ Rate/Hour ║   Status   ║      Event Types          ║");
        System.out.println("╠═══════╬════════════╬═══════════╬════════════╬═══════════════════════════╣");

        boolean hasHalls = false;
        for (Hall hall : halls) {
            if (hall != null) {
                hasHalls = true;
                String eventTypes = "";
                if (hall.getAllowedEventTypes() != null) {
                    eventTypes = String.join(", ", hall.getAllowedEventTypes());
                    if (eventTypes.length() > 24) {
                        eventTypes = eventTypes.substring(0, 21) + "...";
                    }
                }

                System.out.printf("║  %-4d ║    %-7d ║  $%-7.2f ║ %-10s ║ %-25s ║\n",
                        hall.getNumber(),
                        hall.getCapacity(),
                        hall.getHourlyRate(),
                        hall.isAvailable() ? "Available" : "Occupied",
                        eventTypes);
            }
        }

        if (!hasHalls) {
            System.out.println("║                           No halls available                            ║");
        }

        System.out.println("╚═══════╩════════════╩═══════════╩════════════╩═══════════════════════════╝");
    }

    public void displayEventsList(Event[] events) {
        if (events == null) {
            showError("No events data available.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                  EVENTS LIST                                 ║");
        System.out.println("╠════════╦═══════════════╦═══════════════╦══════════╦══════════╦══════════════╣");
        System.out.println("║   ID   ║     Name      ║   Organizer   ║   Date   ║  Status  ║    Hall      ║");
        System.out.println("╠════════╬═══════════════╬═══════════════╬══════════╬══════════╬══════════════╣");

        boolean hasEvents = false;
        for (Event event : events) {
            if (event != null) {
                hasEvents = true;
                String name = event.getName().length() > 13 ?
                        event.getName().substring(0, 10) + "..." : event.getName();
                String organizer = event.getOrganizer().length() > 13 ?
                        event.getOrganizer().substring(0, 10) + "..." : event.getOrganizer();
                String hallInfo = event.getAssignedHall() != null ?
                        "Hall #" + event.getAssignedHall().getNumber() : "Not assigned";
                String status = event.isDepositPaid() ? "Confirmed" : "Pending";

                System.out.printf("║  %-5d ║ %-13s ║ %-13s ║ %-8s ║ %-8s ║ %-12s ║\n",
                        event.getId(), name, organizer, event.getDate(), status, hallInfo);
            }
        }

        if (!hasEvents) {
            System.out.println("║                              No events available                            ║");
        }

        System.out.println("╚════════╩═══════════════╩═══════════════╩══════════╩══════════╩══════════════╝");
    }

    public void displayReservationsList(Reservation[] reservations) {
        if (reservations == null) {
            showError("No reservations data available.");
            return;
        }

        System.out.println("\n╔════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                               RESERVATIONS LIST                               ║");
        System.out.println("╠════════╦═══════════════╦══════════╦══════════════╦═══════════╦═══════════════╣");
        System.out.println("║   ID   ║     Event     ║   Hall   ║ Reserve Date ║  Status   ║  Total Cost   ║");
        System.out.println("╠════════╬═══════════════╬══════════╬══════════════╬═══════════╬═══════════════╣");

        boolean hasReservations = false;
        for (Reservation reservation : reservations) {
            if (reservation != null) {
                hasReservations = true;
                String eventName = reservation.getEvent() != null ?
                        reservation.getEvent().getName() : "Unknown";
                if (eventName.length() > 13) {
                    eventName = eventName.substring(0, 10) + "...";
                }

                String hallInfo = reservation.getHall() != null ?
                        "Hall #" + reservation.getHall().getNumber() : "None";

                System.out.printf("║  %-5d ║ %-13s ║ %-8s ║ %-12s ║ %-9s ║  $%-11.2f ║\n",
                        reservation.getReservationId(),
                        eventName,
                        hallInfo,
                        reservation.getReservationDate(),
                        reservation.getStatus().toUpperCase(),
                        reservation.getTotalCost());
            }
        }

        if (!hasReservations) {
            System.out.println("║                            No reservations available                          ║");
        }

        System.out.println("╚════════╩═══════════════╩══════════╩══════════════╩═══════════╩═══════════════╝");
    }

    public Hall getHallInput() {
        try {
            System.out.println("\n═══════════════════════════════════════");
            System.out.println("        ADD NEW HALL");
            System.out.println("═══════════════════════════════════════");

            int number = getIntInput("Enter hall number: ");
            int capacity = getIntInput("Enter hall capacity: ");
            double hourlyRate = getDoubleInput("Enter hourly rate: $");

            System.out.println("\nSelect hall type:");
            System.out.println("1. Small Hall (wedding, birthday, corporate, meeting)");
            System.out.println("2. Medium Hall (wedding, corporate, conference, exhibition)");
            System.out.println("3. Large Hall (VIP, international_conference, gala, large_corporate)");

            int type = getIntInput("Select type (1-3): ");
            String[] eventTypes;

            switch (type) {
                case 1:
                    eventTypes = new String[]{"wedding", "birthday", "corporate", "meeting"};
                    break;
                case 2:
                    eventTypes = new String[]{"wedding", "corporate", "conference", "exhibition"};
                    break;
                case 3:
                    eventTypes = new String[]{"VIP", "international_conference", "gala", "large_corporate"};
                    break;
                default:
                    showError("Invalid hall type selected.");
                    return null;
            }

            return new Hall(number, capacity, hourlyRate, eventTypes);

        } catch (Exception e) {
            showError("Error creating hall: " + e.getMessage());
            return null;
        }
    }

    public Event getEventInput() {
        try {
            System.out.println("\n═══════════════════════════════════════");
            System.out.println("        CREATE NEW EVENT");
            System.out.println("═══════════════════════════════════════");

            int id = getIntInput("Enter event ID: ");
            String name = getStringInput("Enter event name: ");
            String organizer = getStringInput("Enter organizer name: ");
            String eventType = getStringInput("Enter event type: ");
            String date = getStringInput("Enter event date (DD/MM/YYYY): ");
            String schedule = getStringInput("Enter event schedule (HH:MM - HH:MM): ");
            int attendees = getIntInput("Enter expected number of attendees: ");

            return new Event(id, name, organizer, eventType, date, schedule, attendees);

        } catch (Exception e) {
            showError("Error creating event: " + e.getMessage());
            return null;
        }
    }

    public User getUserInput() {
        try {
            System.out.println("\n═══════════════════════════════════════");
            System.out.println("        CREATE NEW USER");
            System.out.println("═══════════════════════════════════════");

            String name = getStringInput("Enter full name: ");
            String id = getStringInput("Enter user ID: ");
            String email = getStringInput("Enter email: ");
            String phone = getStringInput("Enter phone number: ");

            System.out.println("\nSelect user type:");
            System.out.println("1. Organizer");
            System.out.println("2. Employee");

            int userType = getIntInput("Select type (1-2): ");

            switch (userType) {
                case 1:
                    String companyName = getStringInput("Enter company name: ");
                    return new Organizer(name, id, email, phone, companyName);

                case 2:
                    String employeeCode = getStringInput("Enter employee code: ");
                    String department = getStringInput("Enter department: ");
                    return new Employee(name, id, email, phone, employeeCode, department);

                default:
                    showError("Invalid user type selected.");
                    return null;
            }

        } catch (Exception e) {
            showError("Error creating user: " + e.getMessage());
            return null;
        }
    }

    public String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                showError("Please enter a valid number.");
            }
        }
    }

    public double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                showError("Please enter a valid decimal number.");
            }
        }
    }

    public void showMessage(String message) {
        System.out.println("\n🔵 " + message);
    }

    public void showError(String errorMessage) {
        System.out.println("\n❌ ERROR: " + errorMessage);
    }

    public void showSuccess(String successMessage) {
        System.out.println("\n✅ SUCCESS: " + successMessage);
    }

    public void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    public void clearScreen() {
        // Basic screen clearing - prints empty lines
        for (int i = 0; i < 3; i++) {
            System.out.println();
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public String[] getLoginCredentials() {
        System.out.println("\n═══════════════════════════════════════");
        System.out.println("              LOGIN");
        System.out.println("═══════════════════════════════════════");

        String userId = getStringInput("Enter User ID: ");
        if (userId.isEmpty()) {
            return null;
        }

        return new String[]{userId};
    }

    public void closeScanner() {
        if (scanner != null) {
            scanner.close();
        }
    }
}