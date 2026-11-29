package edu.uwlax.cs364.kantodex.database;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.util.Comparator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public final class QueryRunner {

    private static final Comparator<String> NUMERIC_COMPARATOR = (a, b) -> {
        boolean aNull = (a == null || a.equals("NULL"));
        boolean bNull = (b == null || b.equals("NULL"));
        if (aNull && bNull) return 0;
        if (aNull) return -1;
        if (bNull) return 1;
        return Double.compare(Double.parseDouble(a), Double.parseDouble(b));
    };

    private QueryRunner() {}

    public static void runSqlFileIntoTable(
            String resourcePath, TableView<ObservableList<String>> tableView, Object... params) {
        try (InputStream is = QueryRunner.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("SQL file not found: " + resourcePath);
                return;
            }
            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            runSqlIntoTable(sql, tableView, params);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void runSqlIntoTable(String sql, TableView<ObservableList<String>> tableView, Object... params) {
        tableView.getColumns().clear();
        tableView.getItems().clear();

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();

                for (int i = 1; i <= colCount; i++) {
                    final int colIndex = i - 1;
                    int sqlType = meta.getColumnType(i);
                    TableColumn<ObservableList<String>, String> col = new TableColumn<>(meta.getColumnLabel(i));
                    col.setCellValueFactory(
                            data -> new SimpleStringProperty(data.getValue().get(colIndex)));

                    if (isNumericType(sqlType)) {
                        col.setComparator(NUMERIC_COMPARATOR);
                    }
                    tableView.getColumns().add(col);
                }

                ObservableList<ObservableList<String>> rows = FXCollections.observableArrayList();
                while (rs.next()) {
                    ObservableList<String> row = FXCollections.observableArrayList();
                    for (int i = 1; i <= colCount; i++) {
                        String val = rs.getString(i);
                        row.add(val != null ? val : "NULL");
                    }
                    rows.add(row);
                }
                tableView.setItems(rows);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean isNumericType(int sqlType) {
        return sqlType == Types.INTEGER
                || sqlType == Types.BIGINT
                || sqlType == Types.DECIMAL
                || sqlType == Types.DOUBLE
                || sqlType == Types.FLOAT;
    }
}
