package net.mirai.souldebt.network;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.data.SoulDebtRuntimeState;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class SoulDebtNetworking {
    private static final String NETWORK_VERSION = "1";

    private SoulDebtNetworking() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(NETWORK_VERSION);
        registrar.playToClient(SyncLivesPayload.TYPE, SyncLivesPayload.STREAM_CODEC, SoulDebtNetworking::handleSyncLives);
        registrar.playToClient(PlaySoulDebtEffectPayload.TYPE, PlaySoulDebtEffectPayload.STREAM_CODEC, SoulDebtNetworking::handlePlayEffect);
    }

    public static void syncLives(ServerPlayer player) {
        PacketDistributor.sendToPlayer(
                player,
                new SyncLivesPayload(player.getUUID(), SoulDebtAttachments.getLives(player))
        );
    }

    public static void playEffect(ServerPlayer player, int effectId) {
        if (!SoulDebtConfig.effectsEnabled()) {
            return;
        }

        PacketDistributor.sendToPlayer(player, new PlaySoulDebtEffectPayload(effectId));
    }

    private static void handleSyncLives(SyncLivesPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> SoulDebtRuntimeState.CLIENT_LIVES.put(payload.playerId(), payload.lives()));
    }

    private static void handlePlayEffect(PlaySoulDebtEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null) {
                SoulDebtRuntimeState.CLIENT_PENDING_EFFECTS.put(context.player().getUUID(), payload.effectId());
            }
        });
    }
}
