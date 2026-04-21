package app.controller.page;

import app.controller.component.InsertDataPopup;
import app.core.Navigator;
import app.core.Session;
import app.database.TableQuery;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.*;

import static javafx.scene.control.PopupControl.USE_COMPUTED_SIZE;

public class DatabasePageController {

    @FXML private Label respondLabel;
    @FXML private TextField selectedData;
    @FXML private ComboBox<String> tableChoice;
    @FXML private TableView<Map<String, Object>> dataTable;
    @FXML private Button deleteButton, cancelDeleteButton;

    // Selected data details
    private String columnName;
    private int uniqueId = -1;
    private String value;

    private boolean awaitingDeleteConfirm = false;

    @FXML
    public void initialize() {
        initializeTableNames();
        initializeTables();
    }

    private void initializeTables() {
        // Add click listener to get cell value
        dataTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) { // Single click
                TablePosition pos = dataTable.getSelectionModel().getSelectedCells().stream()
                        .findFirst()
                        .orElse(null);

                if (pos != null) {
                    // Row and column value fetching
                    int row = pos.getRow();
                    int col = pos.getColumn();
                    Map<String, Object> rowData = dataTable.getItems().get(row);
                    columnName = dataTable.getColumns().get(col).getText();

                    // Safe: Get the ID value (could be Integer or other type)
                    Object idObj = rowData.get(dataTable.getColumns().getFirst().getText().toLowerCase());
                    uniqueId = idObj instanceof Integer ? (int) idObj : Integer.parseInt(idObj.toString());

                    // Safe: Convert any value to String using toString()
                    Object cellValue = rowData.get(columnName.toLowerCase());
                    value = cellValue != null ? cellValue.toString() : "";

                    selectedData.setText(value);
                }
            }
        });

        // Enable to choose cell only instead of row
        dataTable.getSelectionModel().setCellSelectionEnabled(true);
        tableChoice.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) loadTable(newVal);
                }
        );

        // Select first table by default
        tableChoice.getSelectionModel().selectFirst();
    }

    /**
     * All database table names fetching function.
     */
    private void initializeTableNames() {
        try {
            List<String> names = TableQuery.getTableNames();
            tableChoice.setItems(FXCollections.observableArrayList(names));
        } catch (SQLException e) {
            System.err.println("Failed to load tables: " + e.getMessage());
        }
    }

    /**
     * Load data from the given table name from database.
     * @param tableName Table name in lowercase and with underscore
     */
    private void loadTable(String tableName) {
        try {
            TableQuery.TableResult result = TableQuery.queryTable(tableName);

            dataTable.getColumns().clear();
            dataTable.getItems().clear();

            for (String col : result.columns()) {
                TableColumn<Map<String, Object>, Object> column = new TableColumn<>(col);
                column.setCellValueFactory(data ->
                        new SimpleObjectProperty<>(data.getValue().get(col))
                );
                column.setMinWidth(USE_COMPUTED_SIZE);  // never shrink below content
                column.setPrefWidth(USE_COMPUTED_SIZE); // size to content
                dataTable.getColumns().add(column);
            }

            dataTable.setItems(FXCollections.observableArrayList(result.rows()));
            dataTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
            autoSizeColumns();

        } catch (SQLException e) {
            System.err.println("Failed to load table '" + tableName + "': " + e.getMessage());
        }
    }

    private void autoSizeColumns() {
        for (TableColumn<Map<String, Object>, ?> col : dataTable.getColumns()) {
            // Measure header text width
            double maxWidth = col.getText().length() * 8.5 + 24; // rough char estimate

            // Measure each cell's content width
            for (Map<String, Object> row : dataTable.getItems()) {
                Object val = row.get(col.getText().toLowerCase());
                if (val != null) {
                    double cellWidth = val.toString().length() * 7.5 + 24;
                    maxWidth = Math.max(maxWidth, cellWidth);
                }
            }
            col.setPrefWidth(maxWidth);
        }
    }

    @FXML
    private void insertDataPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/insertdatapopup.fxml"));
            Stage popup = new Stage();
            popup.setResizable(false);
            popup.setTitle("Insert Data");
            Scene popupScene = new Scene(loader.load());
            InsertDataPopup controller = loader.getController();
            controller.initializeColumnName(tableChoice.getValue());
            popup.setScene(popupScene);
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setOnHidden(e -> loadTable(tableChoice.getValue()));
            popup.show();
        } catch (Exception e) {
            System.err.println("Failed to open popup: " + e.getMessage());
        }
    }

    @FXML
    private void deleteRow() {
        if (uniqueId == -1) {
            respondLabel.setTextFill(Color.RED);
            respondLabel.setText("Please select a row to delete.");
            return;
        }

        if (!awaitingDeleteConfirm) {
            // First click — ask for confirmation
            awaitingDeleteConfirm = true;
            deleteButton.setText("Confirm?");
            deleteButton.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-background-radius: 10; -fx-font-size: 12px; -fx-font-weight: bold;");
            cancelDeleteButton.setVisible(true);
            cancelDeleteButton.setManaged(true);
            respondLabel.setTextFill(Color.web("#e65100"));
            respondLabel.setText("Deleting row ID " + uniqueId + "...");
        } else {
            // Second click — perform the actual delete
            try {
                String tableName = tableChoice.getSelectionModel().getSelectedItem();
                String primaryKeyColumn = dataTable.getColumns().getFirst().getText().toLowerCase();
                if (uniqueId == Session.getCurrentUser().getId() && tableName.equals("users")) {
                    throw new Exception();
                }
                TableQuery.deleteRow(tableName, primaryKeyColumn, uniqueId);

                // Remove the row from the TableView without a full reload
                dataTable.getItems().removeIf(row -> {
                    Object idObj = row.get(primaryKeyColumn);
                    int rowId = idObj instanceof Integer ? (int) idObj : Integer.parseInt(idObj.toString());
                    return rowId == uniqueId;
                });

                respondLabel.setTextFill(Color.GREEN);
                respondLabel.setText("Row ID " + uniqueId + " deleted successfully.");

                // Reset state
                uniqueId = -1;
                value = "";
                selectedData.clear();
                Session.refreshCurrentUser();
            } catch (Exception e) {
                respondLabel.setTextFill(Color.RED);
                respondLabel.setText("Delete failed: " + e.getMessage());
                System.err.println("Delete failed: " + e.getMessage());
            } finally {
                resetDeleteButton();
            }
        }
    }

    @FXML
    private void cancelDelete() {
        resetDeleteButton();
        respondLabel.setTextFill(Color.RED);
        respondLabel.setText("Delete cancelled.");
    }

    private void resetDeleteButton() {
        awaitingDeleteConfirm = false;
        deleteButton.setText("Delete Row");
        deleteButton.setStyle("-fx-background-color: #cca881; -fx-background-radius: 10; -fx-font-size: 12px; -fx-font-weight: bold;");
        cancelDeleteButton.setVisible(false);
        cancelDeleteButton.setManaged(false);
    }

    @FXML
    private void updateData() {
        if (uniqueId == -1 || columnName == null) {
            respondLabel.setTextFill(Color.RED);
            respondLabel.setText("Please select a cell to update.");
            return;
        }

        String tableName = tableChoice.getSelectionModel().getSelectedItem();
        String primaryKeyColumn = dataTable.getColumns().getFirst().getText().toLowerCase();
        String newValue = selectedData.getText();

        try {
            boolean success = TableQuery.updateCell(tableName, columnName.toLowerCase(), newValue, primaryKeyColumn, uniqueId);

            if (success) {
                // Reflect the change in the TableView without reloading
                dataTable.getItems().stream()
                        .filter(row -> {
                            Object idObj = row.get(primaryKeyColumn);
                            int rowId = idObj instanceof Integer ? (int) idObj : Integer.parseInt(idObj.toString());
                            return rowId == uniqueId;
                        })
                        .findFirst()
                        .ifPresent(row -> row.put(columnName.toLowerCase(), newValue));
                dataTable.refresh();

                respondLabel.setTextFill(Color.GREEN);
                respondLabel.setText("Update successful.");
                Session.refreshCurrentUser();
            } else {
                respondLabel.setTextFill(Color.RED);
                respondLabel.setText("Update failed: no rows were affected.");
            }
        } catch (SQLException e) {
            respondLabel.setTextFill(Color.RED);
            respondLabel.setText("Update failed: " + e.getMessage());
            System.err.println("Update failed: " + e.getMessage());
        }
    }

    @FXML
    private void backToSetting() {
        try {
            Navigator.goTo("settingpage", false);
        } catch (Exception e) {
            System.err.println("Failed to back to setting page: " + e.getMessage());
        }
    }

}