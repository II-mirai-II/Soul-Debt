package net.mirai.souldebt.network;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.mirai.souldebt.SoulDebt;
import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.data.SoulDebtRuntimeState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class SoulDebtNetworking {
    private static final String NETWORK_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SoulDebt.MOD_ID, "main"),
            () -> NETWORK_VERSION,
            NETWORK_VERSION::equals,
            NETWORK_VERSION::equals
    );

    private static final AtomicInteger NEXT_PACKET_ID = new AtomicInteger();
    private static boolean registered;

    private SoulDebtNetworking() {
    }

    public static void registerMessages() {
        if (registered) {
            return;
        }
        registered = true;

        CHANNEL.messageBuilder(SyncLivesPayload.class, NEXT_PACKET_ID.getAndIncrement(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncLivesPayload::encode)
                .decoder(SyncLivesPayload::decode)
                .consumerNetworkThread(SoulDebtNetworking::handleSyncLives)
                .add();

        CHANNEL.messageBuilder(PlaySoulDebtEffectPayload.class, NEXT_PACKET_ID.getAndIncrement(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PlaySoulDebtEffectPayload::encode)
                .decoder(PlaySoulDebtEffectPayload::decode)
                .consumerNetworkThread(SoulDebtNetworking::handlePlayEffect)
                .add();
    }

    public static void syncLives(ServerPlayer player) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncLivesPayload(player.getUUID(), SoulDebtAttachments.getLives(player))
        );
    }

    public static void playEffect(ServerPlayer player, int effectId) {
        if (!SoulDebtConfig.effectsEnabled()) {
            return;
        }

        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new PlaySoulDebtEffectPayload(player.getUUID(), effectId));
    }

    private static void handleSyncLives(SyncLivesPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> SoulDebtRuntimeState.CLIENT_LIVES.put(payload.playerId(), payload.lives()));
        context.setPacketHandled(true);
    }

    private static void handlePlayEffect(PlaySoulDebtEffectPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> SoulDebtRuntimeState.enqueueClientEffect(payload.playerId(), payload.effectId()));
        context.setPacketHandled(true);
    }
}
