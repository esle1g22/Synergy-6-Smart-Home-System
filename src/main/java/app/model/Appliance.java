package app.model;

public class Appliance {
    private int id;
    private String name;
    private String picture;
    private String macAddress;
    private String ipAddress;
    private int groupId;
    private int userId;
    private int status;
    private int lockMode;
    private double powerConsumption;

    public Appliance(int id, String name, String picture, String macAddress, String ipAddress, int groupId, int userId, int status, int lockMode, double powerConsumption) {
        this.id = id;
        this.name = name;
        this.picture = picture;
        this.macAddress = macAddress;
        this.ipAddress = ipAddress;
        this.groupId = groupId;
        this.userId = userId;
        this.status = status;
        this.lockMode = lockMode;
        this.powerConsumption = powerConsumption;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPicture() { return picture; }
    public String getMacAddress() { return macAddress; }
    public String getIpAddress() { return ipAddress; }
    public int getGroupId() { return groupId; }
    public int getUserId() { return userId; }
    public int getStatus() { return status; }
    public int getLockMode() { return lockMode; }
    public double getPowerConsumption() { return powerConsumption; }
}