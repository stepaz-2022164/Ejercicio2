package Model;

public class ReservationSystem {
    private Hall[] halls;
    private Event[] events;
    private User[] users;
    private Reservation[] reservations;
    private WaitingList waitingList;
    private int maxHalls;
    private int maxEvents;
    private int maxUsers;
    private int maxReservations;
    private int currentHallsCount;
    private int currentEventsCount;
    private int currentUsersCount;
    private int currentReservationsCount;

    public ReservationSystem(int maxHalls, int maxEvents, int maxUsers, int maxReservations) {
        this.maxHalls = maxHalls;
        this.maxEvents = maxEvents;
        this.maxUsers = maxUsers;
        this.maxReservations = maxReservations;
        this.halls = new Hall[maxHalls];
        this.events = new Event[maxEvents];
        this.users = new User[maxUsers];
        this.reservations = new Reservation[maxReservations];
        this.waitingList = new WaitingList(50);

        this.currentHallsCount = 0;
        this.currentEventsCount = 0;
        this.currentUsersCount = 0;
        this.currentReservationsCount = 0;
    }

    public Hall[] getHalls() {
        return halls;
    }

    public void setHalls(Hall[] halls) {
        this.halls = halls;
    }

    public Event[] getEvents() {
        return events;
    }

    public void setEvents(Event[] events) {
        this.events = events;
    }

    public User[] getUsers() {
        return users;
    }

    public void setUsers(User[] users) {
        this.users = users;
    }

    public Reservation[] getReservations() {
        return reservations;
    }

    public void setReservations(Reservation[] reservations) {
        this.reservations = reservations;
    }

    public WaitingList getWaitingList() {
        return waitingList;
    }

    public void setWaitingList(WaitingList waitingList) {
        this.waitingList = waitingList;
    }

    public boolean addHall(Hall hall) {
        if (currentHallsCount < maxHalls && hall != null) {
            halls[currentHallsCount] = hall;
            currentHallsCount++;
            return true;
        }
        return false;
    }

    public Hall getHallByNumber(int number) {
        for (int i = 0; i < currentHallsCount; i++) {
            if (halls[i] != null && halls[i].getNumber() == number) {
                return halls[i];
            }
        }
        return null;
    }

    public boolean updateHall(Hall hall) {
        if (hall == null) return false;

        for (int i = 0; i < currentHallsCount; i++) {
            if (halls[i] != null && halls[i].getNumber() == hall.getNumber()) {
                halls[i] = hall;
                return true;
            }
        }
        return false;
    }

    public boolean removeHall(int number) {
        for (int i = 0; i < currentHallsCount; i++) {
            if (halls[i] != null && halls[i].getNumber() == number) {
                // Shift remaining elements
                for (int j = i; j < currentHallsCount - 1; j++) {
                    halls[j] = halls[j + 1];
                }
                halls[currentHallsCount - 1] = null;
                currentHallsCount--;
                return true;
            }
        }
        return false;
    }

    public boolean addEvent(Event event) {
        if (currentEventsCount < maxEvents && event != null) {
            events[currentEventsCount] = event;
            currentEventsCount++;
            return true;
        }
        return false;
    }

    public Event getEventById(int id) {
        for (int i = 0; i < currentEventsCount; i++) {
            if (events[i] != null && events[i].getId() == id) {
                return events[i];
            }
        }
        return null;
    }

    public boolean updateEvent(Event event) {
        if (event == null) return false;

        for (int i = 0; i < currentEventsCount; i++) {
            if (events[i] != null && events[i].getId() == event.getId()) {
                events[i] = event;
                return true;
            }
        }
        return false;
    }

    public boolean removeEvent(int id) {
        for (int i = 0; i < currentEventsCount; i++) {
            if (events[i] != null && events[i].getId() == id) {
                // Shift remaining elements
                for (int j = i; j < currentEventsCount - 1; j++) {
                    events[j] = events[j + 1];
                }
                events[currentEventsCount - 1] = null;
                currentEventsCount--;
                return true;
            }
        }
        return false;
    }

    public boolean addUser(User user) {
        if (currentUsersCount < maxUsers && user != null) {
            users[currentUsersCount] = user;
            currentUsersCount++;
            return true;
        }
        return false;
    }

    public User getUserById(String id) {
        for (int i = 0; i < currentUsersCount; i++) {
            if (users[i] != null && users[i].getId().equals(id)) {
                return users[i];
            }
        }
        return null;
    }

    public boolean updateUser(User user) {
        if (user == null) return false;

        for (int i = 0; i < currentUsersCount; i++) {
            if (users[i] != null && users[i].getId().equals(user.getId())) {
                users[i] = user;
                return true;
            }
        }
        return false;
    }

    public boolean removeUser(String id) {
        for (int i = 0; i < currentUsersCount; i++) {
            if (users[i] != null && users[i].getId().equals(id)) {
                // Shift remaining elements
                for (int j = i; j < currentUsersCount - 1; j++) {
                    users[j] = users[j + 1];
                }
                users[currentUsersCount - 1] = null;
                currentUsersCount--;
                return true;
            }
        }
        return false;
    }

    public boolean addReservation(Reservation reservation) {
        if (currentReservationsCount < maxReservations && reservation != null) {
            reservations[currentReservationsCount] = reservation;
            currentReservationsCount++;
            return true;
        }
        return false;
    }

    public Reservation getReservationById(int id) {
        for (int i = 0; i < currentReservationsCount; i++) {
            if (reservations[i] != null && reservations[i].getReservationId() == id) {
                return reservations[i];
            }
        }
        return null;
    }

    public boolean updateReservation(Reservation reservation) {
        if (reservation == null) return false;

        for (int i = 0; i < currentReservationsCount; i++) {
            if (reservations[i] != null &&
                    reservations[i].getReservationId() == reservation.getReservationId()) {
                reservations[i] = reservation;
                return true;
            }
        }
        return false;
    }

    public boolean removeReservation(int id) {
        for (int i = 0; i < currentReservationsCount; i++) {
            if (reservations[i] != null && reservations[i].getReservationId() == id) {
                // Shift remaining elements
                for (int j = i; j < currentReservationsCount - 1; j++) {
                    reservations[j] = reservations[j + 1];
                }
                reservations[currentReservationsCount - 1] = null;
                currentReservationsCount--;
                return true;
            }
        }
        return false;
    }

    public int getCurrentHallsCount() {
        return currentHallsCount;
    }

    public int getCurrentEventsCount() {
        return currentEventsCount;
    }

    public int getCurrentUsersCount() {
        return currentUsersCount;
    }

    public int getCurrentReservationsCount() {
        return currentReservationsCount;
    }
}