package app.core;

import app.database.UserDatabase;
import app.model.User;

public class Session {

    /** Current active user session **/
    private static User currentUser;

    /** Last page name - Uses only when go setting **/
    private static String lastPage;

    /** Last page top bottom - Uses only when go setting **/
    private static Boolean includeTopBottomBar;

    private static String currentPage;

    /** ---------------------- **/
    /** Setters & Getters **/
    /** ---------------------- **/


    public static void setCurrentPage(String page) {
        currentPage = page;
    }

    public static String getCurrentPage() {
        return currentPage;
    }

    // Set current user
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Return the full User object
    public static User getCurrentUser() {
        return currentUser;
    }

    // Return username only (optional)
    public static String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    public static void refreshCurrentUser() {currentUser = UserDatabase.getUserByUsername(currentUser.getUsername());}

    // Remove current user
    public static void removeCurrentUser() {
        currentUser = null;
    }

    // Record last page if going to setting
    public static void setLastPage(String page, Boolean include) {
        if (page.equals("statisticspage") || page.equals("controlpage") || page.equals("solarpage")) {
            lastPage = page;
            includeTopBottomBar = include;
        }
    }

    // Get last page
    public static String getLastPage() {
        return lastPage;
    }

    // Get include top bottom bar flag
    public static Boolean getIncludeTopBottomBar() {
        return includeTopBottomBar;
    }
}