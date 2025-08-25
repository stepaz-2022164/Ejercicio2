package Controller;

import Model.*;
import View.UserInterface;

public class MainController {
    private ReservationSystem reservationSystem;
    private UserInterface userInterface;
    private OrganizerController organizerController;
    private EmployeeController employeeController;

    private boolean systemRunning;

    public MainController() {

        this.reservationSystem = new ReservationSystem(20, 100, 50, 200);
        this.userInterface = new UserInterface();

        this.organizerController = new OrganizerController(reservationSystem, userInterface);
        this.employeeController = new EmployeeController(reservationSystem, userInterface);

        this.systemRunning = false;
    }

    public static void main(String[] args) {
        MainController mainController = new MainController();
        mainController.start();
    }


    public void start() {
        userInterface.showMessage("Starting Hall Reservation System...");

        initializeSystem();

        userInterface.showSuccess("System initialized successfully!");
        userInterface.waitForEnter();

        systemRunning = true;
        while (systemRunning) {
            try {
                userInterface.showMainMenu();
                int choice = userInterface.getIntInput("");

                switch (choice) {
                    case 1:
                        handleOrganizerLogin();
                        break;
                    case 2:
                        handleEmployeeLogin();
                        break;
                    case 3:
                        shutdown();
                        break;
                    default:
                        userInterface.showError("Invalid option. Please select 1-3.");
                        userInterface.waitForEnter();
                }

            } catch (Exception e) {
                userInterface.showError("An unexpected error occurred: " + e.getMessage());
                userInterface.waitForEnter();
            }
        }
    }


    private void handleOrganizerLogin() {
        String[] credentials = userInterface.getLoginCredentials();
        if (credentials == null || credentials[0].isEmpty()) {
            userInterface.showError("Login cancelled.");
            userInterface.waitForEnter();
            return;
        }

        User user = authenticateUser(credentials[0], "Organizer");
        if (user != null && user instanceof Organizer) {
            userInterface.showSuccess("Login successful! Welcome " + user.getName());
            userInterface.waitForEnter();
            routeToController(user);
        } else {
            userInterface.showError("Invalid credentials or user not found.");
            userInterface.waitForEnter();
        }
    }

    private void handleEmployeeLogin() {
        String[] credentials = userInterface.getLoginCredentials();
        if (credentials == null || credentials[0].isEmpty()) {
            userInterface.showError("Login cancelled.");
            userInterface.waitForEnter();
            return;
        }

        User user = authenticateUser(credentials[0], "Employee");
        if (user != null && user instanceof Employee) {
            userInterface.showSuccess("Login successful! Welcome " + user.getName());
            userInterface.waitForEnter();
            routeToController(user);
        } else {
            userInterface.showError("Invalid credentials or user not found.");
            userInterface.waitForEnter();
        }
    }

    public User authenticateUser(String userId, String expectedRole) {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }

        User user = reservationSystem.getUserById(userId.trim());
        if (user != null && user.getRole().equals(expectedRole)) {
            return user;
        }

        return null;
    }

    public void routeToController(User user) {
        if (user == null) {
            userInterface.showError("Invalid user session.");
            return;
        }

        userInterface.setCurrentUser(user);

        if (user instanceof Organizer) {
            organizerController.setCurrentOrganizer((Organizer) user);
            handleUserSession(user);
        } else if (user instanceof Employee) {
            employeeController.setCurrentEmployee((Employee) user);
            handleUserSession(user);
        } else {
            userInterface.showError("Unknown user type.");
        }

        // Clear current user after session ends
        userInterface.setCurrentUser(null);
    }

    public void handleUserSession(User user) {
        boolean sessionActive = true;

        while (sessionActive && systemRunning) {
            try {
                if (user instanceof Organizer) {
                    userInterface.showOrganizerMenu();
                    int choice = userInterface.getIntInput("");
                    sessionActive = handleOrganizerChoice(choice);

                } else if (user instanceof Employee) {
                    userInterface.showEmployeeMenu();
                    int choice = userInterface.getIntInput("");
                    sessionActive = handleEmployeeChoice(choice);
                }

            } catch (Exception e) {
                userInterface.showError("Session error: " + e.getMessage());
                userInterface.waitForEnter();
            }
        }
    }

    private boolean handleOrganizerChoice(int choice) {
        switch (choice) {
            case 1:
                organizerController.requestReservation();
                break;
            case 2:
                organizerController.checkHallAvailability();
                break;
            case 3:
                organizerController.viewMyEvents();
                break;
            case 4:
                organizerController.viewMyReservations();
                break;
            case 5:
                organizerController.cancelMyReservation();
                break;
            case 6:
                organizerController.updateMyProfile();
                break;
            case 7:
                userInterface.showMessage("Logging out...");
                userInterface.waitForEnter();
                return false; // End session
            default:
                userInterface.showError("Invalid option. Please select 1-7.");
                userInterface.waitForEnter();
        }
        return true;
    }

    private boolean handleEmployeeChoice(int choice) {
        switch (choice) {
            case 1:
                employeeController.assignHallToEvent();
                break;
            case 2:
                employeeController.manageWaitingList();
                break;
            case 3:
                employeeController.viewAllReservations();
                break;
            case 4:
                employeeController.processPayments();
                break;
            case 5:
                employeeController.generateStatistics();
                break;
            case 6:
                employeeController.manageHalls();
                break;
            case 7:
                employeeController.manageUsers();
                break;
            case 8:
                employeeController.viewSystemReports();
                break;
            case 9:
                userInterface.showMessage("Logging out...");
                userInterface.waitForEnter();
                return false; // End session
            default:
                userInterface.showError("Invalid option. Please select 1-9.");
                userInterface.waitForEnter();
        }
        return true;
    }

    public void initializeSystem() {
        try {
            createSampleHalls();

            createSampleUsers();

            userInterface.showMessage("System initialization completed:");
            userInterface.showMessage("- " + reservationSystem.getCurrentHallsCount() + " halls created");
            userInterface.showMessage("- " + reservationSystem.getCurrentUsersCount() + " users created");

        } catch (Exception e) {
            userInterface.showError("Error during system initialization: " + e.getMessage());
        }
    }

    private void createSampleHalls() {
        String[] smallEventTypes = {"wedding", "birthday", "corporate", "meeting"};
        reservationSystem.addHall(new Hall(101, 50, 75.00, smallEventTypes));
        reservationSystem.addHall(new Hall(102, 60, 85.00, smallEventTypes));

        String[] mediumEventTypes = {"wedding", "corporate", "conference", "exhibition"};
        reservationSystem.addHall(new Hall(201, 120, 150.00, mediumEventTypes));
        reservationSystem.addHall(new Hall(202, 150, 175.00, mediumEventTypes));

        String[] largeEventTypes = {"VIP", "international_conference", "gala", "large_corporate"};
        reservationSystem.addHall(new Hall(301, 300, 350.00, largeEventTypes));
        reservationSystem.addHall(new Hall(302, 500, 500.00, largeEventTypes));
    }

    private void createSampleUsers() {
        reservationSystem.addUser(new Organizer("Alice Johnson", "1",
                "alice.johnson@eventco.com", "555-0101", "EventCorp LLC"));
        reservationSystem.addUser(new Organizer("Bob Smith", "2",
                "bob.smith@celebrations.com", "555-0102", "Celebrations Inc"));
        reservationSystem.addUser(new Organizer("Carol Davis", "3",
                "carol.davis@wedding.com", "555-0103", "Dream Weddings"));

        reservationSystem.addUser(new Employee("Diana Martinez", "1",
                "diana.martinez@hallcenter.com", "555-0201", "E001", "Reservations"));
        reservationSystem.addUser(new Employee("Eric Wilson", "2",
                "eric.wilson@hallcenter.com", "555-0202", "E002", "Operations"));
        reservationSystem.addUser(new Employee("Fiona Brown", "3",
                "fiona.brown@hallcenter.com", "555-0203", "E003", "Administration"));
    }

    public void shutdown() {
        userInterface.showMessage("Shutting down Hall Reservation System...");

        try {
            systemRunning = false;
            userInterface.closeScanner();

            userInterface.showMessage("Thank you for using Hall Reservation System!");
            userInterface.showMessage("System shutdown completed successfully.");

        } catch (Exception e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        } finally {
            System.exit(0);
        }
    }

    public ReservationSystem getReservationSystem() {
        return reservationSystem;
    }

    public UserInterface getUserInterface() {
        return userInterface;
    }

    public boolean isSystemRunning() {
        return systemRunning;
    }
}