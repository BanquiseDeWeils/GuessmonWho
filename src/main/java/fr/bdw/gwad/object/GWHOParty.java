package fr.bdw.gwad.object;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Species;
import fr.bdw.gwad.Guesswhoaddon;
import fr.bdw.gwad.Utils;
import  net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameMode;
import org.apache.logging.log4j.core.jmx.Server;

public class GWHOParty {

    public ServerPlayerEntity playerOne;
    public ServerPlayerEntity playerTwo;
    public GWHOMapPlate mapPlateCurrent;
    public List<SpeciesWithId> pokemonsList;

    public UUID playerOnePokemonChoose;
    public UUID playerTwoPokemonChoose;

    public int phaseID;

    public GWHOParty() {
        this.phaseID = 0;
    }

    public static class SpeciesWithId {

        public PokemonEntity pokemonEntity;
        public UUID id;
        public Species specie;

        public SpeciesWithId(UUID id, Species specie, PokemonEntity pokemonEntity) {
            this.id = id;
            this.specie = specie;
            this.pokemonEntity = pokemonEntity;
        }

        public UUID getId() {
            return id;
        }

        public Species getSpecie() {
            return specie;
        }

        public PokemonEntity getPokemonEntity() {
            return pokemonEntity;
        }
    }

    public ServerPlayerEntity getPlayerOne() {
        return playerOne;
    }

    public ServerPlayerEntity getPlayerTwo() {
        return playerTwo;
    }

    public GWHOMapPlate getMapPlateCurrent() {
        return mapPlateCurrent;
    }

    public List<SpeciesWithId> getPokemonsList() {
        return pokemonsList;
    }

    public UUID getPlayerOnePokemonChoose() {
        return playerOnePokemonChoose;
    }

    public UUID getPlayerTwoPokemonChoose() {
        return playerTwoPokemonChoose;
    }

    public int getPhaseID() {
        return phaseID;
    }

    public void setPlayerOnePokemonChoose(UUID playerOnePokemonChoose) {
        this.playerOnePokemonChoose = playerOnePokemonChoose;
    }

    public void setPlayerTwoPokemonChoose(UUID playerTwoPokemonChoose) {
        this.playerTwoPokemonChoose = playerTwoPokemonChoose;
    }

    public void setPhaseID(int phaseID) {
        this.phaseID = phaseID;
    }

    public void setPlayerOne(ServerPlayerEntity playerOne) {
        this.playerOne = playerOne;
    }

    public void setPlayerTwo(ServerPlayerEntity playerTwo) {
        this.playerTwo = playerTwo;
    }

    public void setMapPlateCurrent(GWHOMapPlate mapPlateCurrent) {
        this.mapPlateCurrent = mapPlateCurrent;
    }

    public void start(ServerPlayerEntity playerOne, ServerPlayerEntity playerTwo, GWHOMapPlate map, ElementalType elementalType) {
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.mapPlateCurrent = map;
        this.pokemonsList = new ArrayList<>();


        //TELEPORT PLAYERS TO ZONE
        ServerWorld worldPlayerOne = Utils.getWorldFromId(playerOne.getServer(), this.mapPlateCurrent.getWorld());
        ServerWorld worldPlayerTwo = Utils.getWorldFromId(playerTwo.getServer(), this.mapPlateCurrent.getWorld());
        this.playerOne.teleport(worldPlayerOne,
                this.mapPlateCurrent.getPlayerOnePos().getX(),
                this.mapPlateCurrent.getPlayerOnePos().getY(),
                this.mapPlateCurrent.getPlayerOnePos().getZ(),
                this.mapPlateCurrent.getPlayerOnePos().getYaw(),
                this.mapPlateCurrent.getPlayerOnePos().getPitch());

        this.playerTwo.teleport(worldPlayerTwo,
                this.mapPlateCurrent.getPlayerTwoPos().getX(),
                this.mapPlateCurrent.getPlayerTwoPos().getY(),
                this.mapPlateCurrent.getPlayerTwoPos().getZ(),
                this.mapPlateCurrent.getPlayerTwoPos().getYaw(),
                this.mapPlateCurrent.getPlayerTwoPos().getPitch());

        playerOne.changeGameMode(GameMode.CREATIVE);
        playerTwo.changeGameMode(GameMode.CREATIVE);

        List<Species> speciesFromType = Utils.getSpeciesByType(elementalType);
        if(speciesFromType.isEmpty()) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();

        if (speciesFromType.size() < map.posPokemonPlatePOne.size()) {
            throw new IllegalStateException("Pas assez de Pokémon de ce type");
        }
        List<Species> typeShuffled = new ArrayList<>(speciesFromType);
        Collections.shuffle(typeShuffled, random);

        List<Species> typePicked =
                typeShuffled.stream()
                        .limit(map.posPokemonPlatePOne.size())
                        .toList();

        List<Species> typeSortedByHeight =
                typePicked.stream()
                        .sorted(Comparator.comparingDouble(Species::getHeight).reversed())
                        .toList();

        for (int i = 0; i < map.posPokemonPlatePOne.size(); i++) {
            Species species = typeSortedByHeight.get(i);
            PokemonEntity entity = Utils.spawnPokemonEntity(
                    species,
                    worldPlayerOne,
                    map.posPokemonPlatePOne.get(i),
                    false
            );
            this.pokemonsList.add(new SpeciesWithId(UUID.randomUUID(), species, entity));
        }

        for (int i = 0; i < map.posPokemonPlatePTwo.size(); i++) {
            Species species = typeSortedByHeight.get(i);
            PokemonEntity entity = Utils.spawnPokemonEntity(
                    species,
                    worldPlayerTwo,
                    map.posPokemonPlatePTwo.get(i),
                    false
            );
            this.pokemonsList.add(new SpeciesWithId(UUID.randomUUID(), species, entity));
        }


        Text messageChoose = Text.of(Formatting.AQUA + "Vous devez choisir un Pokémon dans la liste à faire de viner à l'autre joueur");
        playerOne.sendMessage(Text.of(messageChoose));
        playerTwo.sendMessage(Text.of(messageChoose));
        this.pokemonsList.forEach((species -> {
            Text chooseMessage = Text.literal("").append(species.getSpecie().getTranslatedName()).append(" >")
                    .styled(style -> style
                            .withClickEvent(new ClickEvent(
                                    ClickEvent.Action.RUN_COMMAND,
                                    "/party choose " + species.getId()
                            ))
                            .withHoverEvent(new HoverEvent(
                                    HoverEvent.Action.SHOW_TEXT,
                                    Text.literal("Choisir ").append(species.getSpecie().getTranslatedName())
                            ))
                            .withUnderline(true)
                            .withColor(Formatting.AQUA)
                            .withBold(true)
                    );

            playerOne.sendMessage(chooseMessage);
            playerTwo.sendMessage(chooseMessage);
        }));

        this.phaseID = 1;
    }

    public SpeciesWithId getPokemonByID(UUID id) {
        Optional<GWHOParty.SpeciesWithId> optSpeciesWithId = Guesswhoaddon.getInstance().getParty().getPokemonsList().stream().filter(p -> p.getId().equals(id)).findFirst();
        return optSpeciesWithId.orElse(null);

    }

}
