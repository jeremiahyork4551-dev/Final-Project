import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Main runs the text menu. It asks the user for input, then hands the real
 * work to HelpDesk and the Ticket classes.
 */
public class Main {
    public static final String DATA_FILE = "tickets.dat";
    public static final String TABLE_HEADER =
            String.format("  %-6s %-9s %-9s %-6s %-12s %s", "ID", "TYPE", "PRIORITY", "SCORE", "STATUS", "TITLE");

    private static Scanner scanner = new Scanner(System.in);
    private static HelpDesk desk;

    public static void main(String[] args) {
        desk = HelpDesk.load(DATA_FILE);
        System.out.println("=== TicketDesk ===");
        System.out.println("Loaded " + desk.getTicketCount() + " ticket(s).");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1) Add ticket  2) View all  3) Find by ID  4) Change status  0) Save & quit");
            int choice = readInt("> ", 0, 4);
            switch (choice) {
                case 1:
                    addTicket();
                    break;
                case 2:
                    viewAll();
                    break;
                case 3:
                    findById();
                    break;
                case 4:
                    changeStatus();
                    break;
                case 0:
                    running = false;
                    break;
            }
        }
        saveAndExit();
    }

    // ---------- Menu options ----------

    /** Option 1: ask for the shared fields, then the fields for the chosen type. */
    private static void addTicket() {
        int type = readInt("Type (1 Hardware, 2 Network, 3 Software): ", 1, 3);
        String title = readLine("Title: ");
        int priority = readInt("Priority (1 Low, 2 Medium, 3 High, 4 Critical): ", 1, 4);

        Ticket t;
        if (type == 1) {
            String device = readLine("Device name: ");
            boolean server = readYesNo("Is it a server? (y/n): ");
            t = new HardwareTicket(desk.generateId(), title, priority, device, server);
        } else if (type == 2) {
            String location = readLine("Location: ");
            int users = readInt("Users affected: ", 1, 100000);
            t = new NetworkTicket(desk.generateId(), title, priority, location, users);
        } else {
            String app = readLine("App name: ");
            boolean security = readYesNo("Security-related? (y/n): ");
            t = new SoftwareTicket(desk.generateId(), title, priority, app, security);
        }
        desk.addTicket(t);
        System.out.println("Ticket #" + t.getId() + " added. Urgency score: " + t.getUrgencyScore());
    }

    /** Option 2: print every ticket, most urgent first. */
    private static void viewAll() {
        ArrayList<Ticket> sorted = desk.getSortedTickets();
        if (sorted.isEmpty()) {
            System.out.println("No tickets yet.");
            return;
        }
        System.out.println(TABLE_HEADER);
        for (Ticket t : sorted) {
            System.out.println(t.toRow());   // polymorphism: each type fills in its own category and score
        }
    }

    /** Option 3: show the full details of one ticket. */
    private static void findById() {
        Ticket t = askForTicket();
        if (t != null) {
            System.out.println(t);
        }
    }

    /** Option 4: move a ticket to Open, In Progress, or Closed. */
    private static void changeStatus() {
        Ticket t = askForTicket();
        if (t == null) {
            return;
        }
        System.out.println("Current status: " + t.getStatus());
        int pick = readInt("New status (1 Open, 2 In Progress, 3 Closed): ", 1, 3);
        String[] statuses = {Ticket.OPEN, Ticket.IN_PROGRESS, Ticket.CLOSED};
        t.setStatus(statuses[pick - 1]);
        System.out.println("Ticket #" + t.getId() + " is now " + t.getStatus() + ".");
    }

    // ---------- Helpers ----------

    /** Asks for an id and returns that ticket, or prints a message and returns null. */
    private static Ticket askForTicket() {
        int id = readInt("Ticket ID: ", 0, Integer.MAX_VALUE);
        Ticket t = desk.findTicket(id);
        if (t == null) {
            System.out.println("No ticket with ID " + id + ".");
        }
        return t;
    }

    private static void saveAndExit() {
        try {
            desk.save(DATA_FILE);
            System.out.println("Saved " + desk.getTicketCount() + " ticket(s). Goodbye.");
        } catch (IOException e) {
            System.out.println("Error: could not save tickets (" + e.getMessage() + ").");
        }
        System.exit(0);
    }

    /** Reads one line. If input runs out (Ctrl+D), saves and exits instead of crashing. */
    private static String nextLine() {
        if (!scanner.hasNextLine()) {
            System.out.println();
            saveAndExit();
        }
        return scanner.nextLine().trim();
    }

    /** Keeps asking until the user types a whole number from min to max. */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine();
            try {
                int n = Integer.parseInt(line);
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException e) {
                // not a number; fall through to the error message
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    /** Keeps asking until the user types something that isn't blank. */
    private static String readLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This can't be blank.");
        }
    }

    /** Keeps asking until the user types y/yes or n/no. */
    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine().toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }
}
