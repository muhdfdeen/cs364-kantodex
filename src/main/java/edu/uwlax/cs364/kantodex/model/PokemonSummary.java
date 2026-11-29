package edu.uwlax.cs364.kantodex.model;

public class PokemonSummary {

    private final int pokedexNum;
    private final String name;

    public PokemonSummary(int pokedexNum, String name) {
        this.pokedexNum = pokedexNum;
        this.name = name;
    }

    public int getPokedexNum() {
        return pokedexNum;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return String.format("#%03d %s", pokedexNum, name);
    }
}
