/**
 * A problem with a physical device: a PC, printer, server, and so on.
 * A broken server affects more people than a broken PC, so servers
 * get an extra 10 urgency points.
 */
public class HardwareTicket extends Ticket {
    private static final long serialVersionUID = 1L;

    private String deviceName;
    private boolean isServer;

    public HardwareTicket(int id, String title, int priority, String deviceName, boolean isServer) {
        super(id, title, priority);
        setDeviceName(deviceName);
        this.isServer = isServer;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public boolean isServer() {
        return isServer;
    }

    public void setDeviceName(String deviceName) {
        if (deviceName == null || deviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Device name cannot be blank.");
        }
        this.deviceName = deviceName.trim();
    }

    public void setServer(boolean isServer) {
        this.isServer = isServer;
    }

    @Override
    public String getCategory() {
        return "Hardware";
    }

    @Override
    public int getUrgencyScore() {
        int bonus = 0;
        if (isServer) {
            bonus = 10;
        }
        return baseScore() + bonus;
    }

    @Override
    public String getDetails() {
        return "  Device:   " + deviceName + (isServer ? " (server)" : "");
    }
}
