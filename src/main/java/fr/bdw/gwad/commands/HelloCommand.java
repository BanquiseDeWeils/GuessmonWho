package fr.bdw.gwad.commands;

import com.cobblemon.mod.common.CobblemonEntities;
import com.cobblemon.mod.common.api.drop.DropTable;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.command.argument.PokemonPropertiesArgumentType;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.pokemon.properties.UncatchableProperty;
import com.mojang.brigadier.CommandDispatcher;
import fr.bdw.gwad.Utils;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class HelloCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("hello")
                        .executes(context -> {
                            Species species = PokemonSpecies.getByName("pikachu");

                            if (species == null) {
                                System.out.println("Espèce introuvable !");
                                return 0;
                            }

                            List<Species> firePokemons =  Utils.getSpeciesByType(ElementalTypes.FIRE);

                            Pokemon pokemon = species.create(5);
                            pokemon.getCustomProperties().add(UncatchableProperty.INSTANCE.uncatchable()); //Rend le Pokémon incapturable

                            PokemonEntity entity = new PokemonEntity(
                                    context.getSource().getWorld(),
                                    pokemon,
                                    CobblemonEntities.POKEMON
                            );


                            entity.setAiDisabled(true);
                            entity.addCommandTag("gwho_pkmn");
                            entity.setCustomNameVisible(false);
                            entity.setBehavioursAreCustom(false);

                            if(context.getSource().getPlayer() == null) return 0;

                            BlockPos pos = context.getSource().getPlayer().getBlockPos();

                            entity.refreshPositionAndAngles(
                                    pos.getX() + 0.5,
                                    pos.getY(),
                                    pos.getZ() + 0.5,
                                    0f,
                                    0f
                            );

                            context.getSource().getWorld().spawnEntity(entity);

                            return 1;
                        })
        );
    }

}
