package dev.robott11.deathlocator.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import dev.robott11.deathlocator.DeathMessageModifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @ModifyVariable(method = "die", at = @At("STORE"), ordinal = 0)
    private Component modifyDeathMessage(Component originalMessage) {
        return DeathMessageModifier.getDeathMessage((ServerPlayer)(Object)this, originalMessage);
    }
}
