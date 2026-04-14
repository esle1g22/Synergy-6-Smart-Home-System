package app.controller.page;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import java.util.*;

public class AdminPage {

    @FXML private Label respondLabel;
    @FXML private TextField selectedData;
    @FXML private ChoiceBox<String> tableChoice;
    @FXML private TableView<Map<String, Object>> dataTable;

    // Simulated DB table registry
    private final Map<String, TableDefinition> tables = new LinkedHashMap<>();

    // Selected data details
    private String columnName;
    private int uniqueId = -1;
    private String value;

    @FXML
    public void initialize() {
        initializeTables();
    }

    private void initializeTables() {
        // Initialize format of tables (columns)
        registerTables();

        // Add click listener to get cell value
        dataTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) { // Single click
                TablePosition pos = dataTable.getSelectionModel().getSelectedCells().stream()
                        .findFirst()
                        .orElse(null);

                if (pos != null) {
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
        tableChoice.setItems(FXCollections.observableArrayList(tables.keySet()));
        tableChoice.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) loadTable(newVal);
                }
        );

        // Select first table by default
        tableChoice.getSelectionModel().selectFirst();
    }

    private void registerTables() {
        List<String> userCols = List.of("id", "name", "email", "password", "postal code");
        tables.put("Users", new TableDefinition(userCols, List.of(
                makeRow(userCols, 1, "Alice",   "alice@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 2, "Bob",     "bob@example.com", "123", "01000"),
                makeRow(userCols, 3, "Charlie", "charlie@example.com", "123", "01000")
        )));

        List<String> productCols = List.of("id", "name", "price", "stock");
        tables.put("Products", new TableDefinition(productCols, List.of(
                makeRow(productCols, 1, "Keyboard", 79.99,  120),
                makeRow(productCols, 2, "Mouse",    29.99,  340),
                makeRow(productCols, 3, "Monitor",  299.99,  45)
        )));

        List<String> orderCols = List.of("order_id", "user", "total", "status");
        tables.put("Orders", new TableDefinition(orderCols, List.of(
                makeRow(orderCols, 1001, "Alice", 109.98, "Shipped"),
                makeRow(orderCols, 1002, "Bob",    29.99, "Pending"),
                makeRow(orderCols, 1003, "Alice", 299.99, "Delivered")
        )));
    }

    private void loadTable(String tableName) {
        TableDefinition def = tables.get(tableName);

        // Reset selected data
        columnName = null;
        uniqueId = -1;
        value = null;
        selectedData.setText("");

        // Rebuild columns dynamically
        dataTable.getColumns().clear();
        for (String col : def.columns()) {
            TableColumn<Map<String, Object>, Object> column = new TableColumn<>(capitalize(col));
            column.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleObjectProperty<>(data.getValue().get(col))
            );

            dataTable.getColumns().add(column);
        }

        dataTable.setItems(FXCollections.observableArrayList(def.rows()));
    }

    // Helper: build a row map from alternating key-value pairs
    private Map<String, Object> row(Object... values) {
        // Paired with column definition at call site via index
        return null; // replaced below
    }

    // Cleaner helper used in registerTables
    private Map<String, Object> makeRow(List<String> cols, Object... values) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < cols.size(); i++) map.put(cols.get(i), values[i]);
        return map;
    }

    private String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // Simple record to hold table metadata
    record TableDefinition(List<String> columns, List<Map<String, Object>> rows) {}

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
}