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
     * User's solar panel implementation toggle
     **/
    private final boolean solarImplementation;
    /**
     * User's solar system size in kW
     **/
    private final double solarSize;
    /**
     * User's battery implementation toggle
     **/
    private final boolean batteryImplementation;
    /**
     * User's battery capacity in kWh
     **/
    private final double batterySize;
    /**
     * User's current battery charge level in kWh
     **/
    private final double batteryRemain;


    /**
     * Constructor for the user class.
     *
     * @param id                    User ID from database.
     * @param username              Username of this user.
     * @param email                 User's email address.
     * @param role                  User's role, might be admin.
     * @param postalCode            User's postal code.
     * @param timeOfUse             User's TOU tariff setting.
     * @param solarImplementation   Whether solar is enabled.
     * @param solarSize             Solar system size in kW.
     * @param batteryImplementation Whether battery is enabled.
     * @param batterySize           Battery capacity in kWh.
     * @param batteryRemain         Current battery charge level in kWh.
     **/
    public User(int id, String username, String email, String role, String postalCode, boolean timeOfUse,
                boolean solarImplementation, double solarSize, boolean batteryImplementation, double batterySize, double batteryRemain) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.postalCode = postalCode;
        this.timeOfUse = timeOfUse;
        this.solarImplementation = solarImplementation;
        this.solarSize = solarSize;
        this.batteryImplementation = batteryImplementation;
        this.batterySize = batterySize;
        this.batteryRemain = batteryRemain;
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
     * Solar implementation getter method.
     *
     * @return True if solar is enabled.
     **/
    public boolean isSolarImplementation() {
        return solarImplementation;
    }

    /**
     * Solar size getter method.
     *
     * @return Solar system size in kW.
     **/
    public double getSolarSize() {
        return solarSize;
    }

    /**
     * Battery implementation getter method.
     *
     * @return True if battery is enabled.
     **/
    public boolean isBatteryImplementation() {
        return batteryImplementation;
    }

    /**
     * Battery size getter method.
     *
     * @return Battery capacity in kWh.
     **/
    public double getBatterySize() {
        return batterySize;
    }

    /**
     * Battery remain getter method.
     *
     * @return Current battery charge level in kWh.
     **/
    public double getBatteryRemain() {
        return batteryRemain;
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