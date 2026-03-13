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
     *
     * @param user user class needed to set
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Current session removal function
     */
    public static void removeCurrentUser() {
        currentUser = null;
    }

}