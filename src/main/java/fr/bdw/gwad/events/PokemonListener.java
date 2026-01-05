package fr.bdw.gwad.events;

import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.PokemonFaintedEvent;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import fr.bdw.gwad.Guesswhoaddon;
import fr.bdw.gwad.manager.MapPlateManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

import java.util.Objects;

public class PokemonListener {

    public static void register() {

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {

            if (!(entity instanceof PokemonEntity pokemon)) {
                return ActionResult.PASS;
            }

            boolean isGWHOPokemon = pokemon.getCommandTags().contains("gwho_pkmn");
            boolean bypassPhaseID = pokemon.getCommandTags().contains("gwho_pkmn_bypass_phase");

            // Seulement nos Pokémon
            if (!isGWHOPokemon) {
                return ActionResult.PASS;
            }

            if (!bypassPhaseID) {
                if (Guesswhoaddon.getInstance().getParty().getPhaseID() != 2) {
                    return ActionResult.FAIL;
                }
            }

            // 💀 One-shot
            pokemon.discard();

            // ❌ empêche les dégâts normaux
            return ActionResult.FAIL;
        });

        LootTableEvents.REPLACE.register((key, original, source, registries) -> {
            Identifier lootId = key.getValue();

            if ("cobblemon".equals(lootId.getNamespace())
                    && lootId.getPath().startsWith("entities/")) {


                // Loot table VIDE
                return LootTable.builder().build();
            }

            return original;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register(
                (LivingEntity entity, DamageSource source) -> {

                    if (!(entity instanceof PokemonEntity pokemon)) {
                        return;
                    }

                    if (!entity.getCommandTags().contains("gwho_pkmn")) {
                        return;
                    }

                    entity.getWorld()
                            .getEntitiesByClass(
                                    ItemEntity.class,
                                    entity.getBoundingBox().expand(2.0),
                                    item -> true
                            )
                            .forEach(Entity::discard);
                }
        );

        CobblemonEvents.POKEMON_ENTITY_SPAWN.subscribe(event -> {
            PokemonEntity pokemon = event.getEntity();
            if (pokemon.getCommandTags().contains("gwho_pkmn")) {
                return;
            }
            var pos = pokemon.getPos();
            for (var entry : MapPlateManager.getBoxMaps().entrySet()) {
                if (entry.getValue().contains(pos)) {
                    pokemon.discard();
                    Guesswhoaddon.getInstance().getLogger().info(
                            "PokemonEntity not origin from GuessWho and was eliminated in zone (" + entry.getKey() + ")"
                    );
                    return;
                }
            }
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient) return true;
            int phaseID = Guesswhoaddon.getInstance().getParty().getPhaseID();
            if (phaseID == 0) return true;
            var centerPos = pos.toCenterPos();
            for (var entry : MapPlateManager.getBoxMaps().entrySet()) {
                if (entry.getValue().contains(centerPos)) {
                    return false;
                }
            }

            return true;
        });
    }

}
