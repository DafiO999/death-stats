package dev.buildwithoutreason.deathstats.mixin;

import dev.buildwithoutreason.deathstats.DeathStats;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void deathstats$join(ClientboundLoginPacket packet, CallbackInfo ci) {
        DeathStats.onJoin();
    }

    @Inject(method = "handleRespawn", at = @At("TAIL"))
    private void deathstats$respawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
        DeathStats.onRespawn();
    }

    @Inject(method = "handleAwardStats", at = @At("TAIL"))
    private void deathstats$stats(ClientboundAwardStatsPacket packet, CallbackInfo ci) {
        DeathStats.onStats(packet.stats());
    }
}
