package fr.bdw.gwad.commands;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.command.argument.PokemonPropertiesArgumentType;
import com.cobblemon.mod.common.command.argument.PokemonStoreArgumentType;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import fr.bdw.gwad.Guesswhoaddon;
import fr.bdw.gwad.Utils;
import fr.bdw.gwad.manager.MapPlateManager;
import fr.bdw.gwad.manager.PartyManager;
import fr.bdw.gwad.object.CoinflipPlayers;
import fr.bdw.gwad.object.GWHOMapPlate;
import fr.bdw.gwad.object.GWHOParty;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.UuidArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.world.gen.structure.Structure;

import java.util.*;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class PartyCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                literal("party")
                        .then(literal("start")
                                .then(argument("map", StringArgumentType.word())
                                        .then(argument("playerOne", EntityArgumentType.player())
                                                .then(argument("playerTwo", EntityArgumentType.player())
                                                        .executes(PartyCommand::startFuncCommand)
                                                        .then(argument("typeSpecies", StringArgumentType.word())
                                                                .executes(ctx -> {
                                                                    String typeSpecies = StringArgumentType.getString(ctx, "typeSpecies");
                                                                    return PartyCommand.startFuncCommand(ctx, typeSpecies);
                                                                }))
                                                )

                                        )))
                        .then(literal("choose")
                                .then(argument("id", UuidArgumentType.uuid())
                                        .executes(ctx -> {
                                            GWHOParty party = Guesswhoaddon.getInstance().getParty();
                                            ServerPlayerEntity player = ctx.getSource().getPlayer();
                                            if (player == null) return 0;
                                            UUID uuidSpecie = UuidArgumentType.getUuid(ctx, "id");

                                            if(party.getPhaseID() != 1) {
                                                player.sendMessage(Text.of("La partie n'est pas en attente du choix des Pokémons."));
                                                return 0;
                                            }

                                            Optional<GWHOParty.SpeciesWithId> optSpeciesWithId = party.getPokemonsList().stream().filter(p -> p.getId().equals(uuidSpecie)).findFirst();
                                            if(optSpeciesWithId.isEmpty()) {
                                                player.sendMessage(Text.of("Ce pokémon ne semble pas existé :("));
                                                return 0;
                                            }

                                            GWHOParty.SpeciesWithId speciesWithId = optSpeciesWithId.get();

                                            if(player.getUuid() == party.getPlayerOne().getUuid()) {
                                                party.setPlayerOnePokemonChoose(speciesWithId.getId());
                                            } else if(player.getUuid() == party.getPlayerTwo().getUuid()) {
                                                party.setPlayerTwoPokemonChoose(speciesWithId.getId());
                                            } else {
                                                player.sendMessage(Text.of("Vous n'êtes pas dans la partie actuellement."));
                                                return 0;
                                            }

                                            player.sendMessage(Text.of(Formatting.GREEN + "Votre Pokémon a bien été choisis !"));

                                            if(party.getPlayerOnePokemonChoose() != null &&
                                                    party.getPlayerTwoPokemonChoose() != null) {
                                                party.setPhaseID(2);

                                                Text message = Text.of("La partie commence après le tirage au sort");

                                                GWHOParty.SpeciesWithId pkmnOneChoose = party.getPokemonByID(party.getPlayerOnePokemonChoose());
                                                GWHOParty.SpeciesWithId pkmnTwoChoose = party.getPokemonByID(party.getPlayerTwoPokemonChoose());

                                                PokemonEntity pokemonGuessOne = Utils.spawnPokemonEntity(
                                                        pkmnOneChoose,
                                                        Utils.getWorldFromId(player.getServer(), party.getMapPlateCurrent().getWorld()),
                                                        party.getMapPlateCurrent().getPokemonGuessOnePos(),
                                                        false
                                                );

                                                PokemonEntity pokemonGuessTwo = Utils.spawnPokemonEntity(
                                                        pkmnTwoChoose,
                                                        Utils.getWorldFromId(player.getServer(), party.getMapPlateCurrent().getWorld()),
                                                        party.getMapPlateCurrent().getPokemonGuessTwoPos(),
                                                        false
                                                );

                                                party.getPokemonsList().add(new GWHOParty.SpeciesWithId(UUID.randomUUID(), pkmnOneChoose.getSpecie(), pokemonGuessOne));
                                                party.getPokemonsList().add(new GWHOParty.SpeciesWithId(UUID.randomUUID(), pkmnTwoChoose.getSpecie(), pokemonGuessTwo));

                                                party.getPlayerOne().sendMessage(message);
                                                party.getPlayerTwo().sendMessage(message);

                                                ServerWorld worldParty = Utils.getWorldFromId(player.getServer(), party.getMapPlateCurrent().getWorld());

                                                if(worldParty != null) {
                                                    CoinflipPlayers.start(worldParty, party.getPlayerOne(), party.getPlayerTwo());
                                                }

                                            }

                                            return 1;
                                        })))
                        .then(literal("reset")
                                .executes(ctx -> {
                                    try {
                                        GWHOParty partyCurrent = Guesswhoaddon.getInstance().getParty();
                                        List<GWHOParty.SpeciesWithId> pokemons = new ArrayList<>(partyCurrent.getPokemonsList());
                                        pokemons.stream()
                                                .map(GWHOParty.SpeciesWithId::getPokemonEntity)
                                                .filter(Objects::nonNull)
                                                .forEach(Entity::discard);

                                        partyCurrent.setPhaseID(0);
                                        partyCurrent.setPlayerOne(null);
                                        partyCurrent.setPlayerTwo(null);
                                        partyCurrent.setPlayerOnePokemonChoose(null);
                                        partyCurrent.setPlayerTwoPokemonChoose(null);
                                        partyCurrent.setMapPlateCurrent(null);
                                        if(partyCurrent.getPokemonsList() != null) {
                                            partyCurrent.getPokemonsList().clear();
                                        }
                                    }catch(Exception e){
                                        System.out.println("Error" + e.getMessage());
                                    }
                                    return 1;
                                }))

        );
    }

    public static int startFuncCommand(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        String typeSpeciesRandom = "fire";
        return startFuncCommand(ctx, typeSpeciesRandom);
    }

    public static int startFuncCommand(CommandContext<ServerCommandSource> ctx, String typeSpecies) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        if (player == null) return 0;
        String mapName = StringArgumentType.getString(ctx, "map");
        ServerPlayerEntity playerOne = EntityArgumentType.getPlayer(ctx, "playerOne");
        ServerPlayerEntity playerTwo = EntityArgumentType.getPlayer(ctx, "playerTwo");
        Optional<GWHOMapPlate> optMapPlate = MapPlateManager.getByName(mapName);
        if (optMapPlate.isEmpty()) {
            player.sendMessage(Text.of("La map choisis n'existe pas, voici la liste des maps dispo:"));
            player.sendMessage(Text.of(" "));
            MapPlateManager.all().forEach((m) -> {
                player.sendMessage(Text.of("- %s".formatted(m.name)));
            });
            return 0;
        }
        GWHOMapPlate mapPlate = optMapPlate.get();
        ElementalType elementalType = ElementalTypes.get(typeSpecies);
        if (elementalType == null) {
            player.sendMessage(Text.of("Le type choisis n'existe pas, voici la liste des types dispo:"));
            player.sendMessage(Text.of(" "));
            ElementalTypes.all().forEach((m) -> {
                player.sendMessage(Text.of("- %s".formatted(m.getName())));
            });
            return 0;
        }
        Guesswhoaddon.getInstance().getParty().start(
                playerOne,
                playerTwo,
                mapPlate,
                elementalType
        );
        ctx.getSource().getPlayer().sendMessage(Text.of(Formatting.GREEN + "La partie a bien été créé et les joueurs ont étaient téléportés"));
        return 1;
    }

}
