package app.util;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Utility class to handle "remember me" function
 * This class handles:
 * - Saving user login details in local file
 * - Remove local file of user login details
 */
public class RememberUser {

    public static Path path = Paths.get("remember.dat");

    /**
     * Remember me file saving function
     * Used to save the user details locally in file if user needed
     *
     * @param username username which user input
     * @param password password which user input
     */
    public static void saveRememberedUser(String username, String password) {
        try (FileWriter writer = new FileWriter("remember.dat")) {
            String content = username + System.lineSeparator() + password;
            writer.write(content);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Remember me data retrieve function
     * To retrieve both last username and password user hopes to keep
     *
     * @return Username and password if exist else only null
     */
    public static String[] getRememberedUser() {
        try {
            List<String> lines = Files.readAllLines(path);
            if (lines.size() >= 2) {
                return new String[]{lines.get(0), lines.get(1)};
            }
        } catch (Exception _) {}
        return null;
    }

    /**
     * Remember me data delete function
     * To delete the whole file for the remember me function
     */
    public static void removeRememberedUser() {
        try {
            Files.deleteIfExists(path);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
