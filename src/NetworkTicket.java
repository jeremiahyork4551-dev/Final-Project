/**
 * A connectivity problem: Wi-Fi down, no internet, a switch offline.
 * The more people affected, the more urgent it is: +1 point per person,
 * capped at 15 so one huge outage can't bury everything else forever.
 */
public class NetworkTicket extends Ticket {
    private static final long serialVersionUID = 1L;

    public static final int MAX_USER_BONUS = 15;

    private String location;
    private int usersAffected;

    public NetworkTicket(int id, String title, int priority, String location, int usersAffected) {
        super(id, title, priority);
        setLocation(location);
        setUsersAffected(usersAffected);
    }

    public String getLocation() {
        return location;
    }

    public int getUsersAffected() {
        return usersAffected;
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be blank.");
        }
        this.location = location.trim();
    }

    public void setUsersAffected(int usersAffected) {
        if (usersAffected < 1) {
            throw new IllegalArgumentException("At least 1 user must be affected.");
        }
        this.usersAffected = usersAffected;
    }

    @Override
    public String getCategory() {
        return "Network";
    }

    @Override
    public int getUrgencyScore() {
        return baseScore() + Math.min(usersAffected, MAX_USER_BONUS);
    }

    @Override
    public String getDetails() {
        return "  Location: " + location + "\n"
                + "  Users affected: " + usersAffected;
    }
}
