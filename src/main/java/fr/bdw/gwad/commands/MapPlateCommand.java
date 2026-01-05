package fr.bdw.gwad.commands;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.pokemon.Species;
import com.jcraft.jorbis.Block;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import fr.bdw.gwad.Guesswhoaddon;
import fr.bdw.gwad.Utils;
import fr.bdw.gwad.config.MapPlateConfig;
import fr.bdw.gwad.manager.MapPlateManager;
import fr.bdw.gwad.object.PosData;
import fr.bdw.gwad.object.GWHOMapPlate;
import fr.bdw.gwad.object.PosData;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class MapPlateCommand {

    private static List<Species> plateTwoSorted;

    static class SpawnEntry {
        Species species;
        PosData pos;

        SpawnEntry(Species s, PosData p) {
            species = s;
            pos = p;
        }

        public Species getSpecies() {
            return species;
        }

        public PosData getPos() {
            return pos;
        }
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                literal("map")
                        .then(literal("create")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            try {
                                                ServerPlayerEntity player = ctx.getSource().getPlayer();
                                                if (player == null) return 0;
                                                if (Guesswhoaddon.getInstance().getParty().phaseID != 0) {
                                                    player.sendMessage(Text.of("Impossible de créer une map quand une partie est en cours."));
                                                    return 0;
                                                }
                                                String mapName = StringArgumentType.getString(ctx, "name");
                                                Optional<GWHOMapPlate> mapExist = MapPlateManager.all().stream().filter((m) -> Objects.equals(m.name, mapName)).findFirst();
                                                if (mapExist.isPresent()) {
                                                    player.sendMessage(Text.of("Une map existe déjà avec ce nom, création impossible."));
                                                    return 0;
                                                }
                                                UUID id = UUID.randomUUID();
                                                GWHOMapPlate mapPlateNew = new GWHOMapPlate(id, mapName);
                                                MapPlateConfig.createMapPlateFile(mapPlateNew, id.toString());
                                                MapPlateManager.loadAll();

                                                player.sendMessage(Text.of("Map créé avec succès."));
                                                return 1;
                                            } catch (IOException e) {
                                                throw new RuntimeException(e);
                                            }
                                        })
                                ))
                        .then(literal("reset")
                                .executes(ctx -> {

                                    return 1;
                                })
                        )
                        .then(literal("setPokemonPlateOne")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                            if (player == null) return 0;
                                            if (Utils.isPartyRunning(player)) return 0;

                                            String mapName = StringArgumentType.getString(ctx, "name");
                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                            if (optMap.isEmpty()) return 0;

                                            GWHOMapPlate map = optMap.get();
                                            map.setPokemonGuessOnePos(
                                                    new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch())
                                            );

                                            if (!saveMap(player, map)) return 0;

                                            player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                            return 1;
                                        })
                                )
                        )
                        .then(literal("setPokemonPlateTwo")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                            if (player == null) return 0;
                                            if (Utils.isPartyRunning(player)) return 0;

                                            String mapName = StringArgumentType.getString(ctx, "name");
                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                            if (optMap.isEmpty()) return 0;

                                            GWHOMapPlate map = optMap.get();
                                            map.setPokemonGuessTwoPos(
                                                    new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch())
                                            );

                                            if (!saveMap(player, map)) return 0;

                                            player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                            return 1;
                                        })
                                )
                        )
                        .then(literal("setPlayerPlateOne")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                            if (player == null) return 0;
                                            if (Utils.isPartyRunning(player)) return 0;

                                            String mapName = StringArgumentType.getString(ctx, "name");
                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                            if (optMap.isEmpty()) return 0;

                                            GWHOMapPlate map = optMap.get();
                                            map.setPlayerOnePos(
                                                    new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch())
                                            );

                                            if (!saveMap(player, map)) return 0;

                                            player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                            return 1;
                                        })
                                )
                        )
                        .then(literal("setPlayerPlateTwo")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                            if (player == null) return 0;
                                            if (Utils.isPartyRunning(player)) return 0;

                                            String mapName = StringArgumentType.getString(ctx, "name");
                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                            if (optMap.isEmpty()) return 0;

                                            GWHOMapPlate map = optMap.get();
                                            map.setPlayerTwoPos(
                                                    new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch())
                                            );

                                            if (!saveMap(player, map)) return 0;

                                            player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                            return 1;
                                        })
                                )
                        )
                        .then(literal("addPokemonGuessPlateOne")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                            if (player == null) return 0;
                                            if (Utils.isPartyRunning(player)) return 0;

                                            String mapName = StringArgumentType.getString(ctx, "name");
                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                            if (optMap.isEmpty()) return 0;

                                            GWHOMapPlate map = optMap.get();
                                            try {

                                                map.addPokemonGuessPlateOne(
                                                        new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch())
                                                );

                                                if (!saveMap(player, map)) return 0;
                                                player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                            } catch (Exception e) {
                                                System.out.println("ERROR " + e.getMessage());
                                            }
                                            return 1;
                                        })
                                )
                        )
                        .then(literal("addPokemonGuessPlateTwo")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                            if (player == null) return 0;
                                            if (Utils.isPartyRunning(player)) return 0;

                                            String mapName = StringArgumentType.getString(ctx, "name");
                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                            if (optMap.isEmpty()) return 0;

                                            GWHOMapPlate map = optMap.get();
                                            map.addPokemonGuessPlateTwo(
                                                    new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch())
                                            );

                                            if (!saveMap(player, map)) return 0;

                                            player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                            return 1;
                                        })
                                )
                        )
                        .then(literal("setZoneMap")
                                .then(argument("position", StringArgumentType.string())
                                        .then(argument("map", StringArgumentType.string())
                                                .executes(ctx -> {
                                                    ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                                    if (player == null) return 0;
                                                    if (Utils.isPartyRunning(player)) return 0;

                                                    String positionName = StringArgumentType.getString(ctx, "position");
                                                    String mapName = StringArgumentType.getString(ctx, "map");
                                                    Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                                    if (optMap.isEmpty()) return 0;

                                                    if(!positionName.equalsIgnoreCase("top") && !positionName.equalsIgnoreCase("bottom")) {
                                                        player.sendMessage(Text.of(Formatting.RED + "La position doit être top ou bottom."));
                                                        return 0;
                                                    }

                                                    GWHOMapPlate map = optMap.get();

                                                    if(positionName.equalsIgnoreCase("top")) {
                                                        map.setZonePosOne(new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch()));
                                                    }else if(positionName.equalsIgnoreCase("bottom")) {
                                                        map.setZonePosTwo(new PosData(Utils.getWorldIDFromPlayer(player), player.getPos(), player.getYaw(), player.getPitch()));
                                                    }

                                                    if (!saveMap(player, map)) return 0;

                                                    if(map.getZonePosOne() != null && map.getZonePosTwo() != null) {
                                                        MapPlateManager.getBoxMaps().remove(map.getId().toString());
                                                        MapPlateManager.getBoxMaps().put(map.getId().toString(), new Box(map.getZonePosOne().toPos(), map.getZonePosTwo().toPos()));
                                                    }

                                                    player.sendMessage(Text.of("Configuration de la map mise à jour."));
                                                    return 1;
                                                }))))
                        .then(literal("testPokemonZoneSpawn")
                                        .then(argument("name", StringArgumentType.word())
                                                        .executes(ctx -> {
                                                            ServerPlayerEntity player = Utils.getPlayer(ctx.getSource());
                                                            if (player == null) return 0;
                                                            if (Utils.isPartyRunning(player)) return 0;

                                                            String mapName = StringArgumentType.getString(ctx, "name");
                                                            Optional<GWHOMapPlate> optMap = MapPlateManager.getMap(player, mapName);
                                                            if (optMap.isEmpty()) return 0;

                                                            GWHOMapPlate map = optMap.get();

                                                            List<Species> fireTypes = Utils.getSpeciesByType(ElementalTypes.FIRE);
                                                            List<Species> grassTypes = Utils.getSpeciesByType(ElementalTypes.GRASS);

                                                            if (fireTypes.isEmpty() || grassTypes.isEmpty()) {
                                                                return 0;
                                                            }

                                                            ThreadLocalRandom random = ThreadLocalRandom.current();

                                                            if (fireTypes.size() < map.posPokemonPlatePOne.size()) {
                                                                throw new IllegalStateException("Pas assez de Pokémon FIRE pour la plate ONE");
                                                            }
                                                            List<Species> fireShuffled = new ArrayList<>(fireTypes);
                                                            Collections.shuffle(fireShuffled, random);

                                                            List<Species> firePicked =
                                                                    fireShuffled.stream()
                                                                            .limit(map.posPokemonPlatePOne.size())
                                                                            .toList();

                                                            List<Species> fireSortedByHeight =
                                                                    firePicked.stream()
                                                                            .sorted(Comparator.comparingDouble(Species::getHeight).reversed())
                                                                            .toList();

                                                            if (grassTypes.size() < map.posPokemonPlatePTwo.size()) {
                                                                throw new IllegalStateException("Pas assez de Pokémon GRASS pour la plate TWO");
                                                            }

                                                            List<Species> grassShuffled = new ArrayList<>(grassTypes);
                                                            Collections.shuffle(grassShuffled, random);

                                                            List<Species> grassPicked =
                                                                    grassShuffled.stream()
                                                                            .limit(map.posPokemonPlatePTwo.size())
                                                                            .toList();

                                                            List<Species> grassSortedByHeight =
                                                                    grassPicked.stream()
                                                                            .sorted(Comparator.comparingDouble(Species::getHeight).reversed())
                                                                            .toList();

                                                            for (int i = 0; i < map.posPokemonPlatePOne.size(); i++) {
                                                                Utils.spawnPokemonEntity(
                                                                        fireSortedByHeight.get(i),
                                                                        ctx.getSource().getWorld(),
                                                                        map.posPokemonPlatePOne.get(i),
                                                                        true
                                                                );
                                                            }

                                                            for (int i = 0; i < map.posPokemonPlatePTwo.size(); i++) {
                                                                Utils.spawnPokemonEntity(
                                                                        grassSortedByHeight.get(i),
                                                                        ctx.getSource().getWorld(),
                                                                        map.posPokemonPlatePTwo.get(i),
                                                                        true
                                                                );
                                                            }

                                                            Species onePickedPokemonForTwo = grassSortedByHeight.get(new Random().nextInt(grassSortedByHeight.size()));
                                                            Species twoPickedPokemonForOne = fireSortedByHeight.get(new Random().nextInt(fireSortedByHeight.size()));

                                                            /*Utils.spawnPokemonEntity(
                                                                    onePickedPokemonForTwo,
                                                                    ctx.getSource().getWorld(),
                                                                    map.pokemonGuessOnePos
                                                            );

                                                            Utils.spawnPokemonEntity(
                                                                    twoPickedPokemonForOne,
                                                                    ctx.getSource().getWorld(),
                                                                    map.pokemonGuessTwoPos
                                                            );

                                                             */

                                                            player.sendMessage(Text.of("Spawning..."));
                                                            return 1;
                                                        })
                                        )
                        )
        );

    }

    private static boolean saveMap(
            ServerPlayerEntity player, GWHOMapPlate map) {
        try {
            MapPlateManager.save(map);
            return true;
        } catch (IOException e) {
            player.sendMessage(Text.of("Erreur lors de la sauvegarde de la map."));
            return false;
        }
    }

}
