package app.core;

import app.model.User;

/**
 * A class to save global variable specifically, act as session
 * This class handles:
 * - Stores user's data
 */
public class Session {

    /** Current active user session **/
    public static User currentUser;

    /**
     * Current user setter method
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

}