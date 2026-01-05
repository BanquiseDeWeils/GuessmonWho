package fr.bdw.gwad.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.bdw.gwad.object.GWHOMapPlate;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MapPlateConfig {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    public static Path createMapPlateFile(GWHOMapPlate newMap, String fileName) throws IOException {

        // config/
        Path configDir = FabricLoader.getInstance().getConfigDir();

        // config/gwad/mapPlate/
        Path mapPlateDir = configDir
                .resolve("gwad")
                .resolve("mapPlate");

        // crée tous les dossiers si absents
        Files.createDirectories(mapPlateDir);

        // config/gwad/mapPlate/<fileName>.json
        Path file = mapPlateDir.resolve(fileName + ".json");

        // crée le fichier s’il n’existe pas
        if (Files.notExists(file)) {
            String json = GSON.toJson(newMap);

            Files.writeString(file, json);
        }

        return file;
    }

    public static void save(GWHOMapPlate data) throws IOException {

        if (data.sourceFile == null) {
            throw new IllegalStateException(
                    "MapPlateData sans fichier source : " + data.id
            );
        }

        String json = GSON.toJson(data);
        Files.writeString(data.sourceFile, json);
    }

}
