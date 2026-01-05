package fr.bdw.gwad;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.CobblemonEntities;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.pokemon.properties.UncatchableProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.bdw.gwad.object.GWHOMapPlate;
import fr.bdw.gwad.object.GWHOParty;
import fr.bdw.gwad.object.PosData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Utils {

    public static List<Species> getSpeciesByType(ElementalType type) {

        return PokemonSpecies.getSpecies().stream()
                .filter(species -> {
                    for (ElementalType t : species.getTypes()) {
                        if (t.equals(type)) {
                            return true;
                        }
                    }
                    return false;
                })
                .filter(Species::getImplemented)
                .collect(Collectors.toList());
    }

    public static String getWorldIDFromPlayer(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Identifier worldId = world.getRegistryKey().getValue();
        return worldId.toString();
    }

    public static ServerWorld getWorldFromId(MinecraftServer server, String worldIdString) {
        Identifier worldId = Identifier.tryParse(worldIdString);
        if (worldId == null) return null;

        RegistryKey<World> worldKey = RegistryKey.of(RegistryKeys.WORLD, worldId);
        return server.getWorld(worldKey);
    }

    public static ServerPlayerEntity getPlayer(ServerCommandSource src) {
        return src.getPlayer();
    }

    public static boolean isPartyRunning(ServerPlayerEntity player) {
        if (Guesswhoaddon.getInstance().getParty().phaseID != 0) {
            player.sendMessage(Text.of("Impossible quand une partie est en cours."));
            return true;
        }
        return false;
    }

    public static PokemonEntity spawnPokemonEntity(GWHOParty.SpeciesWithId species, World world, PosData posData, boolean bypassPhaseParty) {
        return spawnPokemonEntity(species.getSpecie(), world, posData, bypassPhaseParty);
    }

    public static PokemonEntity spawnPokemonEntity(Species species, World world, PosData posData, boolean bypassPhaseParty) {

        if (species == null) {
            System.out.println("Espèce introuvable !");
             return null;
        }

        Pokemon pokemon = species.create(5);
        pokemon.getCustomProperties().add(UncatchableProperty.INSTANCE.uncatchable()); //Rend le Pokémon incapturable

        PokemonEntity entity = new PokemonEntity(
                world,
                pokemon,
                CobblemonEntities.POKEMON
        );


        entity.disableExperienceDropping();
        entity.setAiDisabled(true);
        entity.addCommandTag("gwho_pkmn");
        if(bypassPhaseParty) {
            entity.addCommandTag("gwho_pkmn_bypass_phase");
        }
        entity.setCustomNameVisible(false);
        entity.setBehavioursAreCustom(false);
        entity.setPersistent();

        entity.setYaw(posData.getYaw());
        entity.setPitch(posData.getPitch());

        entity.prevYaw = entity.getYaw();
        entity.prevPitch = entity.getPitch();

        entity.headYaw = entity.getYaw();
        entity.prevHeadYaw = entity.headYaw;

        entity.refreshPositionAfterTeleport(posData.toPos());



        world.spawnEntity(entity);

        return entity;
    }
}
