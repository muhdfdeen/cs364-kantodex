package edu.uwlax.cs364.kantodex.view;

import edu.uwlax.cs364.kantodex.database.QueryRunner;
import javafx.collections.ObservableList;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;

public class PokedexTab extends Tab {

    public PokedexTab() {
        super("Pokédex");
        TableView<ObservableList<String>> pokedexTable = new TableView<>();
        QueryRunner.runSqlFileIntoTable("/pokedex.sql", pokedexTable);

        BorderPane layout = new BorderPane();
        layout.setCenter(pokedexTable);
        setContent(layout);
    }
}
