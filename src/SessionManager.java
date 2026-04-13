/**
 * Holds the currently logged-in user's session data.
 */
public class SessionManager {
    private static SessionManager instance;

    private int userId;
    private String username;
    private String fullName;
    private String role; // "admin" or "customer"

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void login(int userId, String username, String fullName, String role) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public void logout() {
        userId = 0; username = null; fullName = null; role = null;
    }

    public boolean isLoggedIn() { return username != null; }
    public boolean isAdmin()    { return "admin".equals(role); }
    public boolean isCustomer() { return "customer".equals(role); }

    public int    getUserId()   { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName != null ? fullName : username; }
    public String getRole()     { return role; }
}
