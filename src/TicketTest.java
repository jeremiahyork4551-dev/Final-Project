import java.io.File;
import java.util.ArrayList;

/**
 * Simple tests for the ticket classes and HelpDesk. Run with: make test
 * Each check prints PASS or FAIL, and a summary prints at the end.
 */
public class TicketTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testUrgencyScores();
        testValidation();
        testSorting();
        testSaveAndLoad();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** Polymorphism: the same call, getUrgencyScore(), gives each type's own answer. */
    private static void testUrgencyScores() {
        System.out.println("-- Urgency scores --");
        ArrayList<Ticket> list = new ArrayList<>();
        list.add(new HardwareTicket(1, "Front desk PC won't boot", 4, "Dell OptiPlex", false));
        list.add(new NetworkTicket(2, "Wi-Fi down in Room 204", 3, "Room 204", 12));
        list.add(new SoftwareTicket(3, "Excel crashes on startup", 2, "Excel", false));

        check("Critical PC scores 40", list.get(0).getUrgencyScore() == 40);
        check("High network outage, 12 users, scores 42", list.get(1).getUrgencyScore() == 42);
        check("Medium software crash scores 20", list.get(2).getUrgencyScore() == 20);

        check("Server adds 10", new HardwareTicket(4, "Server down", 4, "File server", true).getUrgencyScore() == 50);
        check("User bonus caps at 15", new NetworkTicket(5, "Building outage", 4, "Hall A", 200).getUrgencyScore() == 55);
        check("Security adds 15", new SoftwareTicket(6, "Virus warning", 3, "Antivirus", true).getUrgencyScore() == 45);
    }

    /** Encapsulation: setters reject bad values. */
    private static void testValidation() {
        System.out.println("-- Validation --");
        check("Priority 5 is rejected", throwsError(() -> new SoftwareTicket(1, "Title", 5, "App", false)));
        check("Priority 0 is rejected", throwsError(() -> new SoftwareTicket(1, "Title", 0, "App", false)));
        check("Blank title is rejected", throwsError(() -> new SoftwareTicket(1, "   ", 2, "App", false)));
        check("0 users affected is rejected", throwsError(() -> new NetworkTicket(1, "Title", 2, "Lab", 0)));
        check("Blank device name is rejected", throwsError(() -> new HardwareTicket(1, "Title", 2, "", false)));

        Ticket t = new SoftwareTicket(1, "Title", 2, "App", false);
        check("New tickets start Open", t.getStatus().equals(Ticket.OPEN));
        t.setStatus(Ticket.IN_PROGRESS);
        check("Status can change to In Progress", t.getStatus().equals(Ticket.IN_PROGRESS));
        check("Made-up status is rejected", throwsError(() -> t.setStatus("Done")));
    }

    /** HelpDesk sorts by urgency, highest first, without changing its own list. */
    private static void testSorting() {
        System.out.println("-- HelpDesk --");
        HelpDesk desk = new HelpDesk();
        desk.addTicket(new SoftwareTicket(desk.generateId(), "Excel crashes", 2, "Excel", false));       // 20
        desk.addTicket(new HardwareTicket(desk.generateId(), "PC won't boot", 4, "Dell", false));        // 40
        desk.addTicket(new NetworkTicket(desk.generateId(), "Wi-Fi down", 3, "Room 204", 12));           // 42

        ArrayList<Ticket> sorted = desk.getSortedTickets();
        check("IDs start at 1001", desk.findTicket(1001) != null);
        check("Most urgent is first (42)", sorted.get(0).getUrgencyScore() == 42);
        check("Least urgent is last (20)", sorted.get(2).getUrgencyScore() == 20);
        check("Finding a missing ID returns null", desk.findTicket(9999) == null);

        desk.findTicket(1003).setStatus(Ticket.CLOSED);   // close the most urgent one
        sorted = desk.getSortedTickets();
        check("Closed ticket moves to the bottom", sorted.get(2).getId() == 1003);
        check("Next most urgent moves to the top (40)", sorted.get(0).getUrgencyScore() == 40);
    }

    /** Persistence: tickets and the id counter survive a save and reload. */
    private static void testSaveAndLoad() throws Exception {
        System.out.println("-- Save and load --");
        String file = "test_tickets.dat";
        HelpDesk desk = new HelpDesk();
        desk.addTicket(new NetworkTicket(desk.generateId(), "Wi-Fi down", 3, "Room 204", 12));
        desk.addTicket(new HardwareTicket(desk.generateId(), "PC won't boot", 4, "Dell", true));
        desk.findTicket(1002).setStatus(Ticket.CLOSED);
        desk.save(file);

        HelpDesk loaded = HelpDesk.load(file);
        check("Reloaded desk has 2 tickets", loaded.getTicketCount() == 2);
        check("Reloaded ticket keeps its subclass", loaded.findTicket(1001) instanceof NetworkTicket);
        check("Reloaded ticket keeps its status", loaded.findTicket(1002).getStatus().equals(Ticket.CLOSED));
        check("ID counter continues at 1003", loaded.generateId() == 1003);
        check("Missing file gives an empty desk", HelpDesk.load("no_such_file.dat").getTicketCount() == 0);

        new File(file).delete();
    }

    // ---------- Test helpers ----------

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static boolean throwsError(Runnable code) {
        try {
            code.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}
