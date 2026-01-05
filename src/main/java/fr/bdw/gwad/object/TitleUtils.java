package fr.bdw.gwad.object;

import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class TitleUtils {

    public static void sendTitle(ServerPlayerEntity player,
                                 Text title,
                                 Text subtitle,
                                 int fadeIn,
                                 int stay,
                                 int fadeOut) {

        player.networkHandler.sendPacket(
                new TitleFadeS2CPacket(fadeIn, stay, fadeOut)
        );

        if (title != null) {
            player.networkHandler.sendPacket(
                    new TitleS2CPacket(title)
            );
        }

        if (subtitle != null) {
            player.networkHandler.sendPacket(
                    new SubtitleS2CPacket(subtitle)
            );
        }
    }
}
