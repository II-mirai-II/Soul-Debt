package net.mirai.souldebt.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record SyncLivesPayload(UUID playerId, int lives) {
    public static void encode(SyncLivesPayload payload, FriendlyByteBuf buffer) {
        buffer.writeUUID(payload.playerId());
        buffer.writeVarInt(payload.lives());
    }

    public static SyncLivesPayload decode(FriendlyByteBuf buffer) {
        return new SyncLivesPayload(buffer.readUUID(), buffer.readVarInt());
    }
}
