package net.mirai.souldebt.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.mirai.souldebt.SoulDebt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncLivesPayload(UUID playerId, int lives) implements CustomPacketPayload {
    public static final Type<SyncLivesPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SoulDebt.MOD_ID, "sync_lives"));

    private static final StreamCodec<ByteBuf, UUID> UUID_CODEC =
            ByteBufCodecs.STRING_UTF8.map(UUID::fromString, UUID::toString);

    public static final StreamCodec<ByteBuf, SyncLivesPayload> STREAM_CODEC = StreamCodec.composite(
            UUID_CODEC,
            SyncLivesPayload::playerId,
            ByteBufCodecs.VAR_INT,
            SyncLivesPayload::lives,
            SyncLivesPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
