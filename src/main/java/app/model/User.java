package app.model;

/**
 * A class used to build a model of a user.
 * This class handles:
 * - Setting and retrieve user's data.
 */
public class User {

    /** Unique user id **/
    private int id;
    /** Username **/
    private String username;
    /** User's email address **/
    private String email;
    /** User's role: admin or others **/
    private String role;


    /** Constructor for the user class.
     * @param id User ID from database.
     * @param username Username of this user.
     * @param email User's email address.
     * @param role User's role, might be admin. **/
    public User(int id, String username, String email, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    /** User ID getter method.
     * @return Unique user ID .
     **/
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}