package edu.uwlax.cs364.kantodex.dao;

import edu.uwlax.cs364.kantodex.database.DatabaseManager;
import edu.uwlax.cs364.kantodex.model.PokemonSummary;
import edu.uwlax.cs364.kantodex.model.TeamMember;
import edu.uwlax.cs364.kantodex.model.TrainerTeam;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TeamDao {

    public List<TrainerTeam> findAllTeams() throws SQLException {
        List<TrainerTeam> teams = new ArrayList<>();
        String sql = "SELECT team_id, team_name, trainer_name FROM trainer_team ORDER BY team_id ASC";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                teams.add(
                        new TrainerTeam(rs.getInt("team_id"), rs.getString("team_name"), rs.getString("trainer_name")));
            }
        }
        return teams;
    }

    public List<PokemonSummary> findAllPokemonSummaries() throws SQLException {
        List<PokemonSummary> list = new ArrayList<>();
        String sql = "SELECT pokedex_num, name FROM pokemon ORDER BY pokedex_num ASC";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new PokemonSummary(rs.getInt("pokedex_num"), rs.getString("name")));
            }
        }
        return list;
    }

    public List<TeamMember> findMembersByTeamId(int teamId) throws SQLException {
        List<TeamMember> members = new ArrayList<>();
        String sql = "SELECT tm.member_id, tm.team_id, tm.pokedex_num, p.name AS species_name, "
                + "tm.nickname, tm.level, tm.roster_slot "
                + "FROM team_member tm "
                + "JOIN pokemon p ON tm.pokedex_num = p.pokedex_num "
                + "WHERE tm.team_id = ? "
                + "ORDER BY tm.roster_slot ASC";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    members.add(new TeamMember(
                            rs.getInt("member_id"),
                            rs.getInt("team_id"),
                            rs.getInt("pokedex_num"),
                            rs.getString("species_name"),
                            rs.getString("nickname"),
                            rs.getInt("level"),
                            rs.getInt("roster_slot")));
                }
            }
        }
        return members;
    }

    public TrainerTeam createTeam(String teamName, String trainerName) throws SQLException {
        String sql = "INSERT INTO trainer_team (team_name, trainer_name) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, teamName);
            stmt.setString(2, trainerName);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new TrainerTeam(keys.getInt(1), teamName, trainerName);
                }
            }
        }
        throw new SQLException("Creating team failed, no ID obtained.");
    }

    public void deleteTeam(int teamId) throws SQLException {
        String sql = "DELETE FROM trainer_team WHERE team_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.executeUpdate();
        }
    }

    public void addMember(int teamId, int pokedexNum, String nickname, int level, int rosterSlot) throws SQLException {
        String sql = "INSERT INTO team_member (team_id, pokedex_num, nickname, level, roster_slot) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.setInt(2, pokedexNum);
            if (nickname == null || nickname.isBlank()) {
                stmt.setNull(3, Types.VARCHAR);
            } else {
                stmt.setString(3, nickname.trim());
            }
            stmt.setInt(4, level);
            stmt.setInt(5, rosterSlot);
            stmt.executeUpdate();
        }
    }

    public void updateMember(int memberId, int pokedexNum, String nickname, int level, int rosterSlot)
            throws SQLException {
        String sql = "UPDATE team_member SET pokedex_num = ?, nickname = ?, level = ?, roster_slot = ? "
                + "WHERE member_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pokedexNum);
            if (nickname == null || nickname.isBlank()) {
                stmt.setNull(2, Types.VARCHAR);
            } else {
                stmt.setString(2, nickname.trim());
            }
            stmt.setInt(3, level);
            stmt.setInt(4, rosterSlot);
            stmt.setInt(5, memberId);
            stmt.executeUpdate();
        }
    }

    public void deleteMember(int memberId) throws SQLException {
        String sql = "DELETE FROM team_member WHERE member_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            stmt.executeUpdate();
        }
    }
}
