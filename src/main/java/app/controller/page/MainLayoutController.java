package app.controller.page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import java.io.IOException;


/**
 * Controller for the main application layout.
 * This class handles:
 * - Initialize the content into welcome page
 * - Change content only but not changing top and navigation bar
 * - Set the transparency of the top and navigation bar
 */
public class MainLayoutController {

    /** Local variable to save states */
    private boolean includeTopBottomBar = false;

    /** Container where different pages are dynamically loaded */
    @FXML
    private StackPane contentPane;

    /** Top bar of the application (e.g. title, controls) */
    @FXML
    private HBox topBar;

    /** Navigation bar displayed at the bottom or side */
    @FXML
    private AnchorPane navigationBar;

    /**
     * Initializes the main layout by loading the welcomepage page.
     * No transition effects & No top and navigation bar.
     */
    public void init() throws IOException {
        // Fetching resource from the welcomepage fxml file
        FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/welcomepage.fxml"));
        Node pageNode = loader.load();

        // Invisible top and navigation bar initially
        topBar.setOpacity(0);
        topBar.setMouseTransparent(true);
        navigationBar.setOpacity(0);
        navigationBar.setMouseTransparent(true);

        // Keep clear of the content initially
        contentPane.getChildren().clear();
        contentPane.getChildren().add(pageNode);
    }

    /**
     * Replaces the current page with a new page using a fade-in transition.
     *
     * @param fxmlPage name of the FXML file (without extension)
     * @param includeTopBottomBar whether top and navigation bars should be visible
     * @throws IOException if the FXML file cannot be found or loaded
     */
    public void setPage(String fxmlPage, Boolean includeTopBottomBar) throws IOException {
        // Resource loader for the given page fxml
        FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/" + fxmlPage + ".fxml"));
        Node newPage = loader.load();

        // Fade-in animation for page transition
        FadeTransition ft = new FadeTransition(Duration.millis(500), newPage);
        ft.setFromValue(0);
        ft.setToValue(1);

        // Setup content of the new page and start the animation
        contentPane.getChildren().clear();
        contentPane.getChildren().add(newPage);
        ft.play();

        // Check state of include top and navigation bar
        if (includeTopBottomBar != this.includeTopBottomBar) {
            this.includeTopBottomBar = includeTopBottomBar;
            topBottomBarRefresh(this.includeTopBottomBar);
        }
    }

    /**
     * Shows or hides the top and navigation bars with fade transitions.
     *
     * @param includeTopBottomBar true to show bars, false to hide them
     */
    public void topBottomBarRefresh(Boolean includeTopBottomBar) {

        // Fade-in or out transition initialization
        FadeTransition ft1 = new FadeTransition(Duration.millis(500), topBar);
        FadeTransition ft2 = new FadeTransition(Duration.millis(500), navigationBar);

        // Decide the content should be visible or invisible
        if (includeTopBottomBar) {
            // Make contents visible
            ft1.setFromValue(0);
            ft1.setToValue(1);
            ft1.play();
            ft2.setFromValue(0);
            ft2.setToValue(1);
            ft2.play();

            // Enable interaction when visible
            topBar.setMouseTransparent(false);
            navigationBar.setMouseTransparent(false);

        } else {
            // Make contents invisible
            ft1.setFromValue(1);
            ft1.setToValue(0);
            ft1.play();
            ft2.setFromValue(1);
            ft2.setToValue(0);
            ft2.play();

            // Disable interaction when hidden
            topBar.setMouseTransparent(true);
            navigationBar.setMouseTransparent(true);
        }
    }
}