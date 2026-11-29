package edu.uwlax.cs364.kantodex.model;

public class TrainerTeam {

    private final int teamId;
    private final String teamName;
    private final String trainerName;

    public TrainerTeam(int teamId, String teamName, String trainerName) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.trainerName = trainerName;
    }

    public int getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getTrainerName() {
        return trainerName;
    }

    @Override
    public String toString() {
        return teamName + " (" + trainerName + ")";
    }
}
