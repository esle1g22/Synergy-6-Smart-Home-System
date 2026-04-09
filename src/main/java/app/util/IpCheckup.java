package app.util;

import app.database.ApplianceDatabase;

public class IpCheckup {
    public static String ipCheckup(int applianceId) {
        String ipAddress = ApplianceDatabase.getIpById(applianceId);

        //-- CONNECTION TESTING --//
        //-- UPDATE DB TO NULL IF FAILED

        return ipAddress;
    }
}
