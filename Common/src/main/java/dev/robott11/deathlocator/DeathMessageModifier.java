package dev.robott11.deathlocator;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class DeathMessageModifier {
    public static Component getDeathMessage(ServerPlayer player, Component originalMessage) {
        Vec3 playerPos = player.position();
        return Component.literal(
            String.format(
                "%s [%.0f %.0f %.0f]",
                originalMessage.getString(),
                playerPos.x,
                playerPos.y,
                playerPos.z
            )
        );
    }
}
