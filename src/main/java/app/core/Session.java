package app.core;

import app.model.User;

/**
 * A class to save global variable specifically, act as session.
 * This class handles:
 * - Stores user's login session.
 * - Stores last page status for setting page go back.
 */
public class Session {

    /** Current active user session **/
    private static User currentUser;
    /** Last page name - Uses only when go setting **/
    private static String lastPage;
    /** Last page top bottom - Uses only when go setting **/
    private static Boolean includeTopBottomBar;


    /**
     * Current user setter method.
     * @param user User class needed to set.
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Current user getter method.
     * @return Current session's username.
     */
    public static String getCurrentUser() {
        return currentUser.getUsername();
    }

    /**
     * Current session removal function.
     */
    public static void removeCurrentUser() {
        currentUser = null;
    }

    /**
     * Will record details of last page if going to setting.
     * @param page The last page name without extension (before setting page).
     */
    public static void setLastPage(String page, Boolean include) {
        if (!page.equals("settingpage")) {
            lastPage = page;
            includeTopBottomBar = include;
        }
    }

    /**
     * Current page name getter method.
     * @return The last page name without extension (before setting page).
     */
    public static String getLastPage() {
        return lastPage;
    }

    /**
     * Current page include top bottom bar getter method.
     * @return The requirement of top bottom bar.
     */
    public static Boolean getIncludeTopBottomBar() {
        return includeTopBottomBar;
    }
}