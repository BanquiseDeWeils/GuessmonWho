package fr.bdw.gwad.object;

import net.minecraft.util.math.BlockPos;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class GWHOMapPlate {

    public UUID id;
    public String name;
    public String world;
    public PosData centerPlate;
    public PosData playerOnePos;
    public PosData playerTwoPos;
    public PosData pokemonGuessOnePos;
    public PosData pokemonGuessTwoPos;
    public List<PosData> posPokemonPlatePOne;
    public List<PosData> posPokemonPlatePTwo;
    public PosData zonePosOne;
    public PosData zonePosTwo;
    public transient Path sourceFile;

    public GWHOMapPlate(UUID id, String name, String world, PosData centerPlate, PosData playerOnePos, PosData playerTwoPos, PosData pokemonGuessOnePos, PosData pokemonGuessTwoPos, List<PosData> posPokemonPlatePOne, List<PosData> posPokemonPlatePTwo, PosData zonePosOne, PosData zonePosTwo, Path sourceFile) {
        this.id = id;
        this.name = name;
        this.world = world;
        this.centerPlate = centerPlate;
        this.playerOnePos = playerOnePos;
        this.playerTwoPos = playerTwoPos;
        this.pokemonGuessOnePos = pokemonGuessOnePos;
        this.pokemonGuessTwoPos = pokemonGuessTwoPos;
        this.posPokemonPlatePOne = posPokemonPlatePOne;
        this.posPokemonPlatePTwo = posPokemonPlatePTwo;
        this.zonePosOne = zonePosOne;
        this.zonePosTwo = zonePosTwo;
        this.sourceFile = sourceFile;
    }

    public GWHOMapPlate(UUID uid, String name) {
        this.id = uid;
        this.name = name;
    }

    public void setCenterPlate(PosData centerPlate) {
        this.centerPlate = centerPlate;
    }

    public void setWorld(String world) { this.world = world; }

    public void setPlayerOnePos(PosData playerOnePos) {
        this.playerOnePos = playerOnePos;
        this.world = playerOnePos.getWorld();
    }

    public void setPlayerTwoPos(PosData playerTwoPos) {
        this.playerTwoPos = playerTwoPos;
        this.world = playerTwoPos.getWorld();
    }

    public void setPokemonGuessOnePos(PosData pokemonGuessOnePos) {
        this.pokemonGuessOnePos = pokemonGuessOnePos;
        this.world = pokemonGuessOnePos.getWorld();
    }

    public void setPokemonGuessTwoPos(PosData pokemonGuessTwoPos) {
        this.pokemonGuessTwoPos = pokemonGuessTwoPos;
        this.world = pokemonGuessTwoPos.getWorld();
    }

    public void addPokemonGuessPlateOne(PosData pkmnGPlateOne) {
        this.posPokemonPlatePOne.add(pkmnGPlateOne);
        this.world = pkmnGPlateOne.getWorld();
    }

    public void addPokemonGuessPlateTwo(PosData pkmnGPlateTwo) {
        this.posPokemonPlatePTwo.add(pkmnGPlateTwo);
        this.world = pkmnGPlateTwo.getWorld();
    }

    public void setZonePosOne(PosData zonePosOne) {
        this.zonePosOne = zonePosOne;
    }

    public void setZonePosTwo(PosData zonePosTwo) {
        this.zonePosTwo = zonePosTwo;
    }

    public PosData getZonePosOne() {
        return zonePosOne;
    }

    public PosData getZonePosTwo() {
        return zonePosTwo;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getWorld() {
        return world;
    }

    public PosData getCenterPlate() {
        return centerPlate;
    }

    public PosData getPlayerOnePos() {
        return playerOnePos;
    }

    public PosData getPlayerTwoPos() {
        return playerTwoPos;
    }

    public PosData getPokemonGuessOnePos() {
        return pokemonGuessOnePos;
    }

    public PosData getPokemonGuessTwoPos() {
        return pokemonGuessTwoPos;
    }

    public List<PosData> getPosPokemonPlatePOne() {
        return posPokemonPlatePOne;
    }

    public List<PosData> getPosPokemonPlatePTwo() {
        return posPokemonPlatePTwo;
    }
}
