package app.controller.page;

import app.controller.component.NavigationBarController;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Controller for the main application layout.
 * Handles:
 * - Loading the initial page
 * - Switching pages with fade transition
 * - Showing/hiding top + bottom bars
 * - Updating bottom nav "active" button
 */
public class MainLayoutController {

    /** Tracks whether bars are currently visible */
    private boolean includeTopBottomBar = false;

    /** Container where different pages are dynamically loaded */
    @FXML
    private StackPane contentPane;

    /** Top bar and navigation bar containers */
    @FXML
    private HBox topBar;

    @FXML
    private HBox navigationBar;

    /**
     * Injected controller of the included navigation bar.
     *
     * IMPORTANT:
     * In mainlayout.fxml you must have:
     *   <fx:include fx:id="navBar" source="navigationbar.fxml"/>
     *
     * So JavaFX can inject:
     *   navBarController
     */
    @FXML
    private NavigationBarController navBarController;

    /**
     * Called by Navigator.init().
     * Choose ONE startup page only.
     */
    public void init() throws IOException {
        // setPage("welcomepage", false);
        setPage("controlpage", true);
    }

    /**
     * Switches the displayed page via the main layout controller.
     *
     * @param fxmlPage            name of the FXML file (without extension)
     * @param includeTopBottomBar whether top + bottom bars should be visible
     */
    public void setPage(String fxmlPage, Boolean includeTopBottomBar) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/" + fxmlPage + ".fxml"));
        Node newPage = loader.load();

        // Fade-in animation for the new page
        FadeTransition ft = new FadeTransition(Duration.millis(250), newPage);
        ft.setFromValue(0);
        ft.setToValue(1);

        contentPane.getChildren().clear();
        contentPane.getChildren().add(newPage);
        ft.play();

        // Show/hide bars if state changed
        if (includeTopBottomBar != this.includeTopBottomBar) {
            this.includeTopBottomBar = includeTopBottomBar;
            topBottomBarRefresh(this.includeTopBottomBar);
        }

        // Update bottom nav active highlight
        if (navBarController != null) {
            navBarController.setActive(fxmlPage);
        }
    }

    /**
     * Shows or hides the top and navigation bars with fade transitions.
     */
    public void topBottomBarRefresh(Boolean includeTopBottomBar) {
        FadeTransition ftTop = new FadeTransition(Duration.millis(250), topBar);
        FadeTransition ftBottom = new FadeTransition(Duration.millis(250), navigationBar);

        if (includeTopBottomBar) {
            ftTop.setFromValue(topBar.getOpacity());
            ftTop.setToValue(1);
            ftTop.play();

            ftBottom.setFromValue(navigationBar.getOpacity());
            ftBottom.setToValue(1);
            ftBottom.play();

            // Enable interaction when visible
            topBar.setMouseTransparent(false);
            navigationBar.setMouseTransparent(false);

        } else {
            ftTop.setFromValue(topBar.getOpacity());
            ftTop.setToValue(0);
            ftTop.play();

            ftBottom.setFromValue(navigationBar.getOpacity());
            ftBottom.setToValue(0);
            ftBottom.play();

            // Disable interaction when hidden
            topBar.setMouseTransparent(true);
            navigationBar.setMouseTransparent(true);
        }
    }
}