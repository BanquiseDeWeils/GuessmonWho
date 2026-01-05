package fr.bdw.gwad.object;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Random;

public class CoinflipPlayers {

    private static final int SWITCHES = 5; // nombre d'alternances
    private static final int DELAY_TICKS = 20; // 1 seconde

    public static ServerPlayerEntity start(ServerWorld world, ServerPlayerEntity p1, ServerPlayerEntity p2) {
        MinecraftServer server = world.getServer();
        Random random = new Random();

        // Title initial
        server.getPlayerManager().getPlayerList().forEach(player ->
                TitleUtils.sendTitle(
                        player,
                        Text.literal("Tirage au sort...").formatted(Formatting.GOLD),
                        Text.empty(),
                        10, 40, 10
                )
        );

        for (int i = 0; i < SWITCHES; i++) {
            int index = i;

            server.execute(() -> {
                TickScheduler.schedule(() -> {
                    ServerPlayerEntity shown = (index % 2 == 0) ? p1 : p2;

                    server.getPlayerManager().getPlayerList().forEach(player ->
                            TitleUtils.sendTitle(player, Text.literal("Tirage eu sort"), Text.literal(shown.getName().getString())
                                    .formatted(Formatting.YELLOW), 0, 20, 0)
                    );
                }, index * DELAY_TICKS);
            });
        }

        ServerPlayerEntity winner = random.nextBoolean() ? p1 : p2;

        // Résultat final
        server.execute(() -> {
            TickScheduler.schedule(() -> {

                server.getPlayerManager().getPlayerList().forEach(player ->
                        TitleUtils.sendTitle(player, Text.literal("GAGNANT").formatted(Formatting.GREEN), Text.literal(winner.getName().getString())
                                .formatted(Formatting.AQUA), 0, 20, 0)
                );
            }, SWITCHES * DELAY_TICKS);
        });

        return winner;
    }

}
