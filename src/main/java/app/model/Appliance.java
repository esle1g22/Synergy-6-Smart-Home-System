package app.model;

/**
 * The class as the model of an appliance.
 * This class handles:
 * - Stores all data an appliance have.
 */
public class Appliance {
    /** String of appliances name & picture & MAC address & IP address **/
    private String name, pictureUrl, macAddress, ipAddress;
    /** Appliance's unique ID & Group ID & User's ID & Status (0=off, 1=on) & lock status **/
    private int id, groupId, userId, status, lockMode;
    /** Double value of power consumed in Watt (W) **/
    private double powerConsumption;

    /**
     * Constructor method for the Appliances model class.
     * @param id Appliance's unique id.
     * @param name Assigned appliance's name.
     * @param pictureUrl Appliance's picture path.
     * @param macAddress Appliance's MAC address.
     * @param ipAddress Appliance's IP address, might br empty.
     * @param groupId The group id appliance's belongs to.
     * @param userId The user id appliance's belongs to.
     * @param status On off status of the appliance.
     * @param lockMode Lock mode status.
     * @param powerConsumption Power consumed of the appliance.
     */
    public Appliance(int id, String name, String pictureUrl, String macAddress, String ipAddress, int groupId, int userId, int status, int lockMode, double powerConsumption) {
        this.id = id;
        this.name = name;
        this.pictureUrl = pictureUrl;
        this.macAddress = macAddress;
        this.ipAddress = ipAddress;
        this.groupId = groupId;
        this.userId = userId;
        this.status = status;
        this.lockMode = lockMode;
        this.powerConsumption = powerConsumption;
    }

    /** ID getter method.
     * @return Appliance's unique id.
     **/
    public int getId() { return id; }

    /** Name getter method.
     * @return Appliance's name.
     **/
    public String getName() { return name; }

    /** Picture URL getter method.
     * @return Appliance's picture URL.
     **/
    public String getPictureUrl() { return pictureUrl; }

    /** MAC address getter method.
     * @return Appliance's MAC address.
     **/
    public String getMacAddress() { return macAddress; }

    /** IP address getter method.
     * @return Appliance's IP address.
     **/
    public String getIpAddress() { return ipAddress; }

    /** Group id getter method.
     * @return ID of the group the appliance belongs to.
     **/
    public int getGroupId() { return groupId; }

    /** User id getter method.
     * @return ID of the user who owns the appliance.
     **/
    public int getUserId() { return userId; }

    /** Status getter method.
     * @return Current status of the appliance (e.g., on/off).
     **/
    public int getStatus() { return status; }

    /** Lock mode getter method.
     * @return Lock mode state of the appliance.
     **/
    public int getLockMode() { return lockMode; }

    /** Power consumption getter method.
     * @return Appliance's power consumption value.
     **/
    public double getPowerConsumption() { return powerConsumption; }
}