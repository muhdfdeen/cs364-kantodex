package edu.uwlax.cs364.kantodex;

import edu.uwlax.cs364.kantodex.database.DatabaseManager;
import edu.uwlax.cs364.kantodex.view.PokedexTab;
import edu.uwlax.cs364.kantodex.view.QueriesTab;
import edu.uwlax.cs364.kantodex.view.TeamBuilderTab;
import java.sql.Connection;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TabPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class KantoDex {

    public static class FxApp extends Application {

        @Override
        public void start(Stage stage) {
            if (!verifyDatabaseConnection()) {
                showDatabaseError();
                return;
            }

            TabPane tabPane = new TabPane();
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            tabPane.getTabs().addAll(
                new PokedexTab(),
                new TeamBuilderTab(),
                new QueriesTab()
            );

            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            Scene scene = new Scene(tabPane, screenBounds.getWidth() * 0.80, screenBounds.getHeight() * 0.80);

            stage.setTitle("KantoDex");
            stage.setScene(scene);
            stage.show();
        }

        private boolean verifyDatabaseConnection() {
            try (Connection ignored = DatabaseManager.getConnection()) {
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }

        private void showDatabaseError() {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Connection Error");
            alert.setHeaderText("Could not connect to the KantoDex database.");
            alert.setContentText("Verify your campus VPN connection and check src/main/resources/database.properties.");
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        Application.launch(FxApp.class, args);
    }
}