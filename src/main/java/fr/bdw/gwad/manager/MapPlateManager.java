package fr.bdw.gwad.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.bdw.gwad.Guesswhoaddon;
import fr.bdw.gwad.object.GWHOMapPlate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MapPlateManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // ✅ Mémoire du mod (cache)
    private static final Map<String, GWHOMapPlate> MAPS = new ConcurrentHashMap<>();
    // ✅ Mémoire du mod (cache)
    private static final Map<String, Box> BoxMaps = new ConcurrentHashMap<>();

    // config/gwad/mapPlate
    private static final Path DIR = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("gwad")
            .resolve("mapPlate");

    private MapPlateManager() {}

    /** Charge tous les json et remplit la mémoire (remplace l'ancien cache). */
    public static void loadAll() throws IOException {
        Files.createDirectories(DIR);

        Map<String, GWHOMapPlate> loaded = new HashMap<>();

        try (var stream = Files.list(DIR)) {
            stream
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .forEach(path -> {
                        try {
                            String json = Files.readString(path);
                            GWHOMapPlate data = GSON.fromJson(json, GWHOMapPlate.class);

                            // ✅ Clé: data.id si présent, sinon nom du fichier sans .json
                            String fallbackId = stripJson(path.getFileName().toString());
                            String id = (data != null && data.id.toString() != null && !data.id.toString().isBlank())
                                    ? data.id.toString()
                                    : fallbackId;

                            if (data != null) {
                                data.id = UUID.fromString(id); // normalise
                                data.sourceFile = path;

                                if(data.posPokemonPlatePOne == null) {
                                    data.posPokemonPlatePOne = new ArrayList<>();
                                }


                                if(data.posPokemonPlatePTwo == null) {
                                    data.posPokemonPlatePTwo = new ArrayList<>();
                                }

                                loaded.put(id.toLowerCase(Locale.ROOT), data);
                            }

                        } catch (Exception e) {
                            Guesswhoaddon.getInstance().getLogger().error("[gwad] Erreur lecture mapPlate: " + path);
                        }
                    });
        }

        MAPS.clear();
        MAPS.putAll(loaded);

        MAPS.forEach((id, map) -> {
            if(map.getZonePosOne() != null && map.getZonePosTwo() != null) {
                BoxMaps.put(id, new Box(map.getZonePosOne().toPos(), map.getZonePosTwo().toPos()));
            }
        });

        Guesswhoaddon.getInstance().getLogger().info("[GuessWhoAddon] Map chargées: %s plateaux%n".formatted(MAPS.size()));
    }

    public static Map<String, Box> getBoxMaps() {
        return BoxMaps;
    }

    /** Récupérer une map par id (case-insensitive). */
    public static GWHOMapPlate get(String id) {
        if (id == null) return null;
        return MAPS.get(id.toLowerCase(Locale.ROOT));
    }

    public static Optional<GWHOMapPlate> getByName(String name) {
        if (name == null) return Optional.empty();
        return all().stream().filter((m) -> m.name.equals(name)).findFirst();
    }

    /** Liste en mémoire (read-only). */
    public static Collection<GWHOMapPlate> all() {
        return Collections.unmodifiableCollection(MAPS.values());
    }

    private static String stripJson(String name) {
        return name.endsWith(".json") ? name.substring(0, name.length() - 5) : name;
    }

    public static void save(GWHOMapPlate data) throws IOException {
        if (data.sourceFile == null) {
            throw new IllegalStateException(
                    "MapPlateData sans fichier source : " + data.id
            );
        }
        try {
            String json = GSON.toJson(data);
            Files.writeString(data.sourceFile, json);
        } catch(Exception e) {
            System.out.printf("ERROR %s", e.getMessage());
        }


    }

    public static Optional<GWHOMapPlate> getMap(
            ServerPlayerEntity player, String name) {

        Optional<GWHOMapPlate> map = MapPlateManager.getByName(name);
        if (map.isEmpty()) {
            player.sendMessage(Text.of("Cette map ne semble pas exister."));
        }
        return map;
    }

}
