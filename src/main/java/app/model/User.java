package app.model;

/**
 * A class used to build a model of a user.
 * This class handles:
 * - Setting and retrieve user's data.
 */
public class User {

    /**
     * Unique user id
     **/
    private final int id;
    /**
     * Username
     **/
    private final String username;
    /**
     * User's email address
     **/
    private final String email;
    /**
     * User's role: admin or others
     **/
    private final String role;
    /**
     * User's postal code
     **/
    private final String postalCode;
    /**
     * User's time-of-use tariff setting
     **/
    private final boolean timeOfUse;


    /**
     * Constructor for the user class.
     *
     * @param id         User ID from database.
     * @param username   Username of this user.
     * @param email      User's email address.
     * @param role       User's role, might be admin.
     * @param postalCode User's postal code.
     * @param timeOfUse  User's TOU tariff setting.
     **/
    public User(int id, String username, String email, String role, String postalCode, boolean timeOfUse) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.postalCode = postalCode;
        this.timeOfUse = timeOfUse;
    }

    /**
     * User ID getter method.
     *
     * @return Unique user ID.
     **/
    public int getId() {
        return id;
    }

    /**
     * Username getter method.
     *
     * @return Username.
     **/
    public String getUsername() {
        return username;
    }

    /**
     * Email address getter method.
     *
     * @return User's email address.
     **/
    public String getEmail() {
        return email;
    }

    /**
     * Role getter method.
     *
     * @return User's role, admin or else.
     **/
    public String getRole() {
        return role;
    }

    /**
     * Postal code getter method.
     *
     * @return User's postal code.
     **/
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Time-of-use tariff getter method.
     *
     * @return True if TOU tariff is enabled.
     **/
    public boolean isTimeOfUse() {
        return timeOfUse;
    }

    /**
     * Admin checking method.
     *
     * @return True if role is admin, else false.
     **/
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}