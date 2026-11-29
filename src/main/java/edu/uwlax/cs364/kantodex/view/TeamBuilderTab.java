package edu.uwlax.cs364.kantodex.view;

import edu.uwlax.cs364.kantodex.dao.TeamDao;
import edu.uwlax.cs364.kantodex.model.PokemonSummary;
import edu.uwlax.cs364.kantodex.model.TeamMember;
import edu.uwlax.cs364.kantodex.model.TrainerTeam;
import java.sql.SQLException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TeamBuilderTab extends Tab {

    private final TeamDao teamDao = new TeamDao();

    private final ComboBox<TrainerTeam> teamSelector = new ComboBox<>();
    private final TextField newTeamNameField = new TextField();
    private final TextField newTrainerNameField = new TextField();

    private final TableView<TeamMember> rosterTable = new TableView<>();

    private final ComboBox<PokemonSummary> speciesBox = new ComboBox<>();
    private final TextField nicknameField = new TextField();
    private final TextField levelField = new TextField("50");
    private final ComboBox<Integer> slotBox = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6));

    public TeamBuilderTab() {
        super("Team Builder");

        BorderPane layout = new BorderPane();
        layout.setTop(buildTopBar());
        layout.setCenter(buildRosterTable());
        layout.setRight(buildMemberForm());

        setContent(layout);

        loadSpecies();
        loadTeams(null);
    }

    private VBox buildTopBar() {
        teamSelector.setPromptText("Select a Team");
        teamSelector.setPrefWidth(260);
        teamSelector.setOnAction(e -> loadSelectedTeamRoster());

        Button deleteTeamBtn = new Button("Delete Team");
        deleteTeamBtn.setOnAction(e -> handleDeleteTeam());

        HBox selectRow = new HBox(10, new Label("Active Team:"), teamSelector, deleteTeamBtn);

        newTeamNameField.setPromptText("Team Name");
        newTrainerNameField.setPromptText("Trainer Name");
        Button createTeamBtn = new Button("Create Team");
        createTeamBtn.setOnAction(e -> handleCreateTeam());

        HBox createRow = new HBox(10, new Label("New Team:"), newTeamNameField, newTrainerNameField, createTeamBtn);

        VBox topBox = new VBox(10, selectRow, createRow, new Separator());
        topBox.setPadding(new Insets(10));
        return topBox;
    }

    private TableView<TeamMember> buildRosterTable() {
        TableColumn<TeamMember, Integer> slotCol = new TableColumn<>("Slot");
        slotCol.setCellValueFactory(new PropertyValueFactory<>("rosterSlot"));
        slotCol.setPrefWidth(60);

        TableColumn<TeamMember, String> speciesCol = new TableColumn<>("Species");
        speciesCol.setCellValueFactory(new PropertyValueFactory<>("speciesName"));
        speciesCol.setPrefWidth(160);

        TableColumn<TeamMember, String> nicknameCol = new TableColumn<>("Nickname");
        nicknameCol.setCellValueFactory(new PropertyValueFactory<>("nickname"));
        nicknameCol.setPrefWidth(160);

        TableColumn<TeamMember, Integer> levelCol = new TableColumn<>("Level");
        levelCol.setCellValueFactory(new PropertyValueFactory<>("level"));
        levelCol.setPrefWidth(80);

        rosterTable.getColumns().addAll(List.of(slotCol, speciesCol, nicknameCol, levelCol));
        rosterTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        return rosterTable;
    }

    private VBox buildMemberForm() {
        speciesBox.setPromptText("Choose Pokémon");
        speciesBox.setPrefWidth(190);
        nicknameField.setPromptText("Optional");
        slotBox.getSelectionModel().selectFirst();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Species:"), 0, 0);
        grid.add(speciesBox, 1, 0);
        grid.add(new Label("Nickname:"), 0, 1);
        grid.add(nicknameField, 1, 1);
        grid.add(new Label("Level (1-100):"), 0, 2);
        grid.add(levelField, 1, 2);
        grid.add(new Label("Slot (1-6):"), 0, 3);
        grid.add(slotBox, 1, 3);

        Button addBtn = new Button("Add Member");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleAddMember());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setMaxWidth(Double.MAX_VALUE);
        updateBtn.setOnAction(e -> handleUpdateMember());

        Button removeBtn = new Button("Remove Selected");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> handleRemoveMember());

        VBox formBox = new VBox(12, new Label("Roster Member Editor"), grid, addBtn, updateBtn, removeBtn);
        formBox.setPadding(new Insets(10, 15, 10, 15));
        formBox.setPrefWidth(300);
        return formBox;
    }

    private void loadSpecies() {
        try {
            speciesBox.setItems(FXCollections.observableArrayList(teamDao.findAllPokemonSummaries()));
            if (!speciesBox.getItems().isEmpty()) {
                speciesBox.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            showError("Failed to load Pokémon list", e.getMessage());
        }
    }

    private void loadTeams(Integer selectTeamId) {
        try {
            List<TrainerTeam> teams = teamDao.findAllTeams();
            teamSelector.setItems(FXCollections.observableArrayList(teams));

            if (teams.isEmpty()) {
                rosterTable.getItems().clear();
                return;
            }

            if (selectTeamId != null) {
                for (TrainerTeam t : teams) {
                    if (t.getTeamId() == selectTeamId) {
                        teamSelector.getSelectionModel().select(t);
                        loadSelectedTeamRoster();
                        return;
                    }
                }
            }
            teamSelector.getSelectionModel().selectFirst();
            loadSelectedTeamRoster();
        } catch (SQLException e) {
            showError("Failed to load teams", e.getMessage());
        }
    }

    private void loadSelectedTeamRoster() {
        TrainerTeam activeTeam = teamSelector.getValue();
        if (activeTeam == null) {
            rosterTable.getItems().clear();
            return;
        }
        try {
            List<TeamMember> members = teamDao.findMembersByTeamId(activeTeam.getTeamId());
            rosterTable.setItems(FXCollections.observableArrayList(members));
        } catch (SQLException e) {
            showError("Failed to load roster", e.getMessage());
        }
    }

    private void populateForm(TeamMember member) {
        for (PokemonSummary p : speciesBox.getItems()) {
            if (p.getPokedexNum() == member.getPokedexNum()) {
                speciesBox.getSelectionModel().select(p);
                break;
            }
        }
        nicknameField.setText(member.getNickname() != null ? member.getNickname() : "");
        levelField.setText(String.valueOf(member.getLevel()));
        slotBox.getSelectionModel().select(Integer.valueOf(member.getRosterSlot()));
    }

    private void handleCreateTeam() {
        String teamName = newTeamNameField.getText().trim();
        String trainerName = newTrainerNameField.getText().trim();
        if (teamName.isEmpty() || trainerName.isEmpty()) {
            showError("Missing Input", "Enter both a team name and a trainer name.");
            return;
        }

        try {
            TrainerTeam created = teamDao.createTeam(teamName, trainerName);
            newTeamNameField.clear();
            newTrainerNameField.clear();
            loadTeams(created.getTeamId());
        } catch (SQLException e) {
            showError("Could not create team", e.getMessage());
        }
    }

    private void handleDeleteTeam() {
        TrainerTeam activeTeam = teamSelector.getValue();
        if (activeTeam == null) {
            showError("No Team Selected", "Select a team to delete.");
            return;
        }

        try {
            teamDao.deleteTeam(activeTeam.getTeamId());
            loadTeams(null);
        } catch (SQLException e) {
            showError("Could not delete team", e.getMessage());
        }
    }

    private void handleAddMember() {
        TrainerTeam activeTeam = teamSelector.getValue();
        PokemonSummary species = speciesBox.getValue();
        Integer slot = slotBox.getValue();
        if (activeTeam == null || species == null || slot == null) {
            showError("Missing Selection", "Select a team, Pokémon species, and slot.");
            return;
        }

        Integer level = parseLevel();
        if (level == null) {
            return;
        }

        try {
            teamDao.addMember(activeTeam.getTeamId(), species.getPokedexNum(), nicknameField.getText(), level, slot);
            nicknameField.clear();
            loadSelectedTeamRoster();
        } catch (SQLException e) {
            showError("Database Constraint Error", e.getMessage());
        }
    }

    private void handleUpdateMember() {
        TeamMember selected = rosterTable.getSelectionModel().getSelectedItem();
        PokemonSummary species = speciesBox.getValue();
        Integer slot = slotBox.getValue();
        if (selected == null || species == null || slot == null) {
            showError("No Member Selected", "Select a roster member from the table to update.");
            return;
        }

        Integer level = parseLevel();
        if (level == null) {
            return;
        }

        try {
            teamDao.updateMember(selected.getMemberId(), species.getPokedexNum(), nicknameField.getText(), level, slot);
            loadSelectedTeamRoster();
        } catch (SQLException e) {
            showError("Database Constraint Error", e.getMessage());
        }
    }

    private void handleRemoveMember() {
        TeamMember selected = rosterTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No Member Selected", "Select a roster member from the table to remove.");
            return;
        }

        try {
            teamDao.deleteMember(selected.getMemberId());
            loadSelectedTeamRoster();
        } catch (SQLException e) {
            showError("Could not remove member", e.getMessage());
        }
    }

    private Integer parseLevel() {
        try {
            return Integer.parseInt(levelField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Invalid Level", "Level must be a whole number.");
            return null;
        }
    }

    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Team Builder Error");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
