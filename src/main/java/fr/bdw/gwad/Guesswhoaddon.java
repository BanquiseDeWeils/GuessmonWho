package fr.bdw.gwad;

import com.mojang.brigadier.CommandDispatcher;
import fr.bdw.gwad.commands.HelloCommand;
import fr.bdw.gwad.commands.MapPlateCommand;
import fr.bdw.gwad.commands.PartyCommand;
import fr.bdw.gwad.events.PokemonListener;
import fr.bdw.gwad.manager.MapPlateManager;
import fr.bdw.gwad.manager.PartyManager;
import fr.bdw.gwad.object.GWHOParty;
import fr.bdw.gwad.object.TickScheduler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Guesswhoaddon implements ModInitializer {

    private String modId = "gwad";
    private static Guesswhoaddon INSTANCE;
    GWHOParty party;
    private Path modConfigDir;
    private Path mapPlateDir;

    @Override
    public void onInitialize() {
        INSTANCE = this;
        TickScheduler.init();
        CommandRegistrationCallback.EVENT.register(this::registerCommands);
        PokemonListener.register();
        this.party = new GWHOParty();
        Path configDir = FabricLoader.getInstance().getConfigDir();

        this.modConfigDir = configDir.resolve(modId);
        this.mapPlateDir = configDir.resolve(modId).resolve("mapPlate");
        try {
            Files.createDirectories(this.modConfigDir);
            Files.createDirectories(this.mapPlateDir);
            MapPlateManager.loadAll();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Guesswhoaddon getInstance() {
        return INSTANCE;
    }

    public GWHOParty getParty() {
        return party;
    }

    public Logger getLogger() {
        return LoggerFactory.getLogger(modId);
    }

    private void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher,
                                  CommandRegistryAccess registryAccess,
                                  CommandManager.RegistrationEnvironment environment) {
        HelloCommand.register(dispatcher);
        PartyCommand.register(dispatcher);
        MapPlateCommand.register(dispatcher);
    }
}
