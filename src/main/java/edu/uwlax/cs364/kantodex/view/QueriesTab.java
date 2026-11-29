package edu.uwlax.cs364.kantodex.view;

import edu.uwlax.cs364.kantodex.database.QueryRunner;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class QueriesTab extends Tab {

    public QueriesTab() {
        super("Advanced Queries");

        Map<String, String> queries = new LinkedHashMap<>();
        queries.put("1.1 Average Base Stats by Primary Type", "/queries/type_average.sql");
        queries.put("1.2 Top 10 Fast Physical Attackers", "/queries/fast_attacker.sql");
        queries.put("1.3 Strongest Trainer Teams", "/queries/best_team.sql");
        queries.put("2.1 High-Defense Types (Avg > 75)", "/queries/defensive_types.sql");
        queries.put("2.2 Full Team Roster (Team 1)", "/queries/full_roster.sql");
        queries.put("2.3 Unpicked Pokémon", "/queries/unpicked_pokemon.sql");
        queries.put("3.1 Above-Average Special Stat", "/queries/special_above_average.sql");
        queries.put("3.2 Heavyweight Primary Types", "/queries/heavyweight_type.sql");
        queries.put("3.3 Physical & Special Powerhouses", "/queries/powerhouse.sql");

        ComboBox<String> querySelector = new ComboBox<>(FXCollections.observableArrayList(queries.keySet()));
        TableView<ObservableList<String>> resultsTable = new TableView<>();

        querySelector.setOnAction(event -> loadSelectedQuery(queries, querySelector, resultsTable));

        querySelector.getSelectionModel().selectFirst();
        loadSelectedQuery(queries, querySelector, resultsTable);

        setOnSelectionChanged(event -> {
            if (isSelected()) {
                loadSelectedQuery(queries, querySelector, resultsTable);
            }
        });

        VBox topBar = new VBox(10, querySelector);
        topBar.setPadding(new Insets(10));

        BorderPane layout = new BorderPane();
        layout.setTop(topBar);
        layout.setCenter(resultsTable);
        setContent(layout);
    }

    private void loadSelectedQuery(
            Map<String, String> queries,
            ComboBox<String> querySelector,
            TableView<ObservableList<String>> resultsTable) {
        String selected = querySelector.getValue();
        if (selected != null) {
            QueryRunner.runSqlFileIntoTable(queries.get(selected), resultsTable);
        }
    }
}
