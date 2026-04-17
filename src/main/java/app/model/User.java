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
    private String phone;
    private String postalCode;
    private String country;
    private String password;


    /** Constructor for the user class.
     * @param id User ID from database.
     * @param username Username of this user.
     * @param email User's email address.
     * @param role User's role, might be admin. **/
    public User(int id, String username, String email, String role, String postalCode) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.postalCode = postalCode;
    }

    /** User ID getter method.
     * @return Unique user ID.
     **/
    public int getId() {
        return id;
    }

    /** Username getter method.
     * @return Username.
     **/
    public String getUsername() {
        return username;
    }

    /** Email address getter method.
     * @return User's email address.
     **/
    public String getEmail() {
        return email;
    }

    /** Role getter method.
     * @return User's role, admin or else.
     **/
    public String getRole() {
        return role;
    }

    /** Admin checking method.
     * @return True if role is admin, else false.
     **/

    public String getPhone() { return phone; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setPassword(String newPass) {
        this.password = newPass;
    }

    public String getPassword() {
        return password;
    }
}