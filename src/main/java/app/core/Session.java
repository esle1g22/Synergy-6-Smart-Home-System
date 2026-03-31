package app.core;

import app.model.User;

/**
 * A class to save global variable specifically, act as session
 * This class handles:
 * - Stores user's data
 */
public class Session {

    /** Current active user session **/
    private static User currentUser;

    /** Last page name - Uses only when go setting **/
    private static String lastPage;

    /** Last page top bottom - Uses only when go setting **/
    private static Boolean includeTopBottomBar;

    /**
     * Current user setter method
     *
     * @param user user class needed to set
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Current user getter method
     */
    public static String getCurrentUser() {
        return currentUser.getUsername();
    }

    /**
     * Current session removal function
     */
    public static void removeCurrentUser() {
        currentUser = null;
    }

    /**
     * Will record details of last page if going to setting
     *
     * @param page last page name
     */
    public static void setLastPage(String page, Boolean include) {
        if (!page.equals("settingpage")) {
            lastPage = page;
            includeTopBottomBar = include;
        }
    }

    /**
     * Current page name getter method
     */
    public static String getLastPage() {
        return lastPage;
    }

    /**
     * Current page include top bottom bar getter method
     */
    public static Boolean getIncludeTopBottomBar() {
        return includeTopBottomBar;
    }
}