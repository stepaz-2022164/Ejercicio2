package Controller;

import Model.*;
import View.UserInterface;

public class MainController {
    // System components
    private ReservationSystem reservationSystem;
    private UserInterface userInterface;
    private OrganizerController organizerController;
    private EmployeeController employeeController;

    // System running state
    private boolean systemRunning;

    /**
     * Constructor to initialize MainController and system components
     */
    public MainController() {
        // Initialize system with reasonable capacities
        this.reservationSystem = new ReservationSystem(20, 100, 50, 200);
        this.userInterface = new UserInterface();

        // Initialize specialized controllers
        this.organizerController = new OrganizerController(reservationSystem, userInterface);
        this.employeeController = new EmployeeController(reservationSystem, userInterface);

        this.systemRunning = false;
    }

    /**
     * Main method to start the application
     * Entry point for the Hall Reservation System
     */
    public static void main(String[] args) {
        MainController mainController = new MainController();
        mainController.start();
    }

    /**
     * Start the main system loop
     * Initializes system data and handles main program flow
     */
    public void start() {
        userInterface.showMessage("Starting Hall Reservation System...");

        // Initialize system with default data
        initializeSystem();

        userInterface.showSuccess("System initialized successfully!");
        userInterface.waitForEnter();

        systemRunning = true;

        // Main application loop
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

    /**
     * Handle organizer login process
     */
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

    /**
     * Handle employee login process
     */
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

    /**
     * Authenticate user based on ID and expected role
     * @param userId The user ID to authenticate
     * @param expectedRole The expected role (Organizer or Employee)
     * @return User object if authentication successful, null otherwise
     */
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

    /**
     * Route user to appropriate controller based on their role
     * @param user The authenticated user
     */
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

    /**
     * Handle user session and menu navigation
     * @param user The current user in session
     */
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

    /**
     * Handle organizer menu choices
     * @param choice The menu option selected
     * @return true to continue session, false to logout
     */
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
        return true; // Continue session
    }

    /**
     * Handle employee menu choices
     * @param choice The menu option selected
     * @return true to continue session, false to logout
     */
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
        return true; // Continue session
    }

    /**
     * Initialize system with default data
     * Creates sample halls, users, and system configuration
     */
    public void initializeSystem() {
        try {
            // Create sample halls (minimum 4 required)
            createSampleHalls();

            // Create sample users
            createSampleUsers();

            userInterface.showMessage("System initialization completed:");
            userInterface.showMessage("- " + reservationSystem.getCurrentHallsCount() + " halls created");
            userInterface.showMessage("- " + reservationSystem.getCurrentUsersCount() + " users created");

        } catch (Exception e) {
            userInterface.showError("Error during system initialization: " + e.getMessage());
        }
    }

    /**
     * Create sample halls for the system
     */
    private void createSampleHalls() {
        // Small halls
        String[] smallEventTypes = {"wedding", "birthday", "corporate", "meeting"};
        reservationSystem.addHall(new Hall(101, 50, 75.00, smallEventTypes));
        reservationSystem.addHall(new Hall(102, 60, 85.00, smallEventTypes));

        // Medium halls
        String[] mediumEventTypes = {"wedding", "corporate", "conference", "exhibition"};
        reservationSystem.addHall(new Hall(201, 120, 150.00, mediumEventTypes));
        reservationSystem.addHall(new Hall(202, 150, 175.00, mediumEventTypes));

        // Large halls
        String[] largeEventTypes = {"VIP", "international_conference", "gala", "large_corporate"};
        reservationSystem.addHall(new Hall(301, 300, 350.00, largeEventTypes));
        reservationSystem.addHall(new Hall(302, 500, 500.00, largeEventTypes));
    }

    /**
     * Create sample users for the system
     */
    private void createSampleUsers() {
        // Sample organizers
        reservationSystem.addUser(new Organizer("Alice Johnson", "ORG001",
                "alice.johnson@eventco.com", "555-0101", "EventCorp LLC"));
        reservationSystem.addUser(new Organizer("Bob Smith", "ORG002",
                "bob.smith@celebrations.com", "555-0102", "Celebrations Inc"));
        reservationSystem.addUser(new Organizer("Carol Davis", "ORG003",
                "carol.davis@wedding.com", "555-0103", "Dream Weddings"));

        // Sample employees
        reservationSystem.addUser(new Employee("Diana Martinez", "EMP001",
                "diana.martinez@hallcenter.com", "555-0201", "E001", "Reservations"));
        reservationSystem.addUser(new Employee("Eric Wilson", "EMP002",
                "eric.wilson@hallcenter.com", "555-0202", "E002", "Operations"));
        reservationSystem.addUser(new Employee("Fiona Brown", "EMP003",
                "fiona.brown@hallcenter.com", "555-0203", "E003", "Administration"));
    }

    /**
     * Shutdown the system gracefully
     * Performs cleanup operations and exits
     */
    public void shutdown() {
        userInterface.showMessage("Shutting down Hall Reservation System...");

        try {
            // Perform any necessary cleanup
            systemRunning = false;

            // Close UI resources
            userInterface.closeScanner();

            userInterface.showMessage("Thank you for using Hall Reservation System!");
            userInterface.showMessage("System shutdown completed successfully.");

        } catch (Exception e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        } finally {
            // Force exit to ensure program terminates
            System.exit(0);
        }
    }

    /**
     * Get the reservation system instance
     * @return The current ReservationSystem instance
     */
    public ReservationSystem getReservationSystem() {
        return reservationSystem;
    }

    /**
     * Get the user interface instance
     * @return The current UserInterface instance
     */
    public UserInterface getUserInterface() {
        return userInterface;
    }

    /**
     * Check if system is currently running
     * @return true if system is running, false otherwise
     */
    public boolean isSystemRunning() {
        return systemRunning;
    }
}