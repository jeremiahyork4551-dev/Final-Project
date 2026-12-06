import java.io.Serializable;

/**
 * Ticket is the abstract parent class for every kind of help desk ticket.
 *
 * It holds the data every ticket shares (id, title, priority, status) and
 * declares the methods each subclass must fill in for itself:
 * getCategory(), getUrgencyScore(), and getDetails().
 */
public abstract class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    // The only three statuses a ticket is allowed to have
    public static final String OPEN = "Open";
    public static final String IN_PROGRESS = "In Progress";
    public static final String CLOSED = "Closed";

    private int id;
    private String title;
    private int priority;   // 1 = Low, 2 = Medium, 3 = High, 4 = Critical
    private String status;

    /**
     * Creates a new ticket. Every ticket starts out as "Open".
     * Title and priority go through their setters so they get validated.
     */
    public Ticket(int id, String title, int priority) {
        this.id = id;
        setTitle(title);
        setPriority(priority);
        this.status = OPEN;
    }

    // ---------- Getters ----------

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    // ---------- Setters (with validation) ----------

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank.");
        }
        this.title = title.trim();
    }

    public void setPriority(int priority) {
        if (priority < 1 || priority > 4) {
            throw new IllegalArgumentException("Priority must be from 1 to 4.");
        }
        this.priority = priority;
    }

    public void setStatus(String status) {
        if (!status.equals(OPEN) && !status.equals(IN_PROGRESS) && !status.equals(CLOSED)) {
            throw new IllegalArgumentException("Status must be Open, In Progress, or Closed.");
        }
        this.status = status;
    }

    // ---------- Abstract methods: each subclass writes its own version ----------

    /** Returns "Hardware", "Network", or "Software". */
    public abstract String getCategory();

    /** Returns how urgent this ticket is. Higher numbers get worked first. */
    public abstract int getUrgencyScore();

    /** Returns the fields that only this kind of ticket has, as text. */
    public abstract String getDetails();

    // ---------- Shared methods ----------

    /** Every urgency score starts here: priority x 10. Subclasses add a bonus. */
    protected int baseScore() {
        return priority * 10;
    }

    /** Returns the priority as a word, like "High". */
    public String getPriorityName() {
        String[] names = {"Low", "Medium", "High", "Critical"};
        return names[priority - 1];
    }

    /** One line for the "View all" table. Lines up with Main.TABLE_HEADER. */
    public String toRow() {
        return String.format("  %-6d %-9s %-9s %-6d %-12s %s",
                id, getCategory(), getPriorityName(), getUrgencyScore(), status, title);
    }

    /** Full details for the "Find by ID" option. */
    @Override
    public String toString() {
        return "Ticket #" + id + " (" + getCategory() + ")\n"
                + "  Title:    " + title + "\n"
                + "  Priority: " + getPriorityName() + " (" + priority + ")\n"
                + "  Status:   " + status + "\n"
                + "  Urgency:  " + getUrgencyScore() + "\n"
                + getDetails();
    }
}
