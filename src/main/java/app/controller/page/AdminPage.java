package app.controller.page;

import app.core.Navigator;
import app.database.TableQuery;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import java.sql.SQLException;
import java.util.*;

import static javafx.scene.control.PopupControl.USE_COMPUTED_SIZE;

public class AdminPage {

    @FXML private Label respondLabel;
    @FXML private TextField selectedData;
    @FXML private ChoiceBox<String> tableChoice;
    @FXML private TableView<Map<String, Object>> dataTable;

    // Selected data details
    private String columnName;
    private int uniqueId = -1;
    private String value;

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
    private void deleteRow() {
        respondLabel.setTextFill(Color.RED);
        respondLabel.setText("Delete successful");
    }

    @FXML
    private void updateData() {
        respondLabel.setTextFill(Color.GREEN);
        respondLabel.setText("Update successful");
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