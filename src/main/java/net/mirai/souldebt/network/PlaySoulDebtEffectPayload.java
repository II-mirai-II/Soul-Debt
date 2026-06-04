package net.mirai.souldebt.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record PlaySoulDebtEffectPayload(UUID playerId, int effectId) {
    public static final int PURCHASE_SUCCESS = 1;
    public static final int PURCHASE_FAILED = 2;
    public static final int LIFE_CONSUMED = 3;
    public static final int ITEMS_LOST = 4;
    public static final int XP_LOST = 5;

    public static void encode(PlaySoulDebtEffectPayload payload, FriendlyByteBuf buffer) {
        buffer.writeUUID(payload.playerId());
        buffer.writeVarInt(payload.effectId());
    }

    public static PlaySoulDebtEffectPayload decode(FriendlyByteBuf buffer) {
        return new PlaySoulDebtEffectPayload(buffer.readUUID(), buffer.readVarInt());
    }
}
