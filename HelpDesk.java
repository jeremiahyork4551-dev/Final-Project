import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * HelpDesk owns the list of tickets and everything that works on the whole
 * list: adding, finding, sorting, saving, and loading.
 *
 * The list holds the parent type (Ticket), so it can store all three
 * kinds of tickets at once.
 */
public class HelpDesk implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int FIRST_ID = 1001;

    private ArrayList<Ticket> tickets;
    private int nextId;

    public HelpDesk() {
        tickets = new ArrayList<>();
        nextId = FIRST_ID;
    }

    /** Hands out the next ticket number and moves the counter up by one. */
    public int generateId() {
        int id = nextId;
        nextId++;
        return id;
    }

    public void addTicket(Ticket t) {
        if (t == null) {
            throw new IllegalArgumentException("Cannot add an empty ticket.");
        }
        tickets.add(t);
    }

    /** Returns the ticket with this id, or null if there isn't one. */
    public Ticket findTicket(int id) {
        for (Ticket t : tickets) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    public int getTicketCount() {
        return tickets.size();
    }

    /**
     * Returns a copy of the list sorted for the technician:
     * 1. Closed tickets go to the bottom (no work left on them).
     * 2. Otherwise, highest urgency score first.
     * 3. Ties go to the older ticket (lower id).
     * The original list is not changed.
     */
    public ArrayList<Ticket> getSortedTickets() {
        ArrayList<Ticket> copy = new ArrayList<>(tickets);
        copy.sort((a, b) -> {
            boolean aClosed = a.getStatus().equals(Ticket.CLOSED);
            boolean bClosed = b.getStatus().equals(Ticket.CLOSED);
            if (aClosed != bClosed) {
                return aClosed ? 1 : -1;                           // closed tickets sink
            }
            if (a.getUrgencyScore() != b.getUrgencyScore()) {
                return b.getUrgencyScore() - a.getUrgencyScore();  // higher score first
            }
            return a.getId() - b.getId();                          // then older first
        });
        return copy;
    }

    /** Writes this whole HelpDesk (list + id counter) to a file. */
    public void save(String filename) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(this);
        }
    }

    /**
     * Reads a HelpDesk back from a file.
     * If the file doesn't exist yet, or can't be read, starts with an empty desk.
     */
    public static HelpDesk load(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return new HelpDesk();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (HelpDesk) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Warning: could not read " + filename + ". Starting with no tickets.");
            return new HelpDesk();
        }
    }
}
