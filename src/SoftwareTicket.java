/**
 * A problem with a program: crashes, errors, install issues.
 * Security-related problems (like a virus warning) get an extra 15 points.
 */
public class SoftwareTicket extends Ticket {
    private static final long serialVersionUID = 1L;

    private String appName;
    private boolean securityRelated;

    public SoftwareTicket(int id, String title, int priority, String appName, boolean securityRelated) {
        super(id, title, priority);
        setAppName(appName);
        this.securityRelated = securityRelated;
    }

    public String getAppName() {
        return appName;
    }

    public boolean isSecurityRelated() {
        return securityRelated;
    }

    public void setAppName(String appName) {
        if (appName == null || appName.trim().isEmpty()) {
            throw new IllegalArgumentException("App name cannot be blank.");
        }
        this.appName = appName.trim();
    }

    public void setSecurityRelated(boolean securityRelated) {
        this.securityRelated = securityRelated;
    }

    @Override
    public String getCategory() {
        return "Software";
    }

    @Override
    public int getUrgencyScore() {
        int bonus = 0;
        if (securityRelated) {
            bonus = 15;
        }
        return baseScore() + bonus;
    }

    @Override
    public String getDetails() {
        return "  App:      " + appName + (securityRelated ? " (security-related)" : "");
    }
}
