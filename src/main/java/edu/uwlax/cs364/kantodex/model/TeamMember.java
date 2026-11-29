package edu.uwlax.cs364.kantodex.model;

public class TeamMember {

    private final int memberId;
    private final int teamId;
    private final int pokedexNum;
    private final String speciesName;
    private final String nickname;
    private final int level;
    private final int rosterSlot;

    public TeamMember(
            int memberId, int teamId, int pokedexNum, String speciesName, String nickname, int level, int rosterSlot) {
        this.memberId = memberId;
        this.teamId = teamId;
        this.pokedexNum = pokedexNum;
        this.speciesName = speciesName;
        this.nickname = nickname;
        this.level = level;
        this.rosterSlot = rosterSlot;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getTeamId() {
        return teamId;
    }

    public int getPokedexNum() {
        return pokedexNum;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public String getNickname() {
        return nickname;
    }

    public int getLevel() {
        return level;
    }

    public int getRosterSlot() {
        return rosterSlot;
    }
}
