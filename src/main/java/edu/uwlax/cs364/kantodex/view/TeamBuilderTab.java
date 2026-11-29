package edu.uwlax.cs364.kantodex.view;

import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.layout.StackPane;

public class TeamBuilderTab extends Tab {

    public TeamBuilderTab() {
        super("Team Builder");
        setContent(new StackPane(new Label("Team CRUD controls will go here.")));
    }
}
