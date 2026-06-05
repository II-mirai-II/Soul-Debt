package net.mirai.souldebt.network;

import io.netty.buffer.ByteBuf;
import net.mirai.souldebt.SoulDebt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PlaySoulDebtEffectPayload(int effectId) implements CustomPacketPayload {
    public static final int PURCHASE_SUCCESS = 1;
    public static final int PURCHASE_FAILED = 2;
    public static final int LIFE_CONSUMED = 3;
    public static final int ITEMS_LOST = 4;
    public static final int XP_LOST = 5;
    public static final int ITEMS_AND_XP_LOST = 6;

    public static final Type<PlaySoulDebtEffectPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SoulDebt.MOD_ID, "play_effect"));

    public static final StreamCodec<ByteBuf, PlaySoulDebtEffectPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            PlaySoulDebtEffectPayload::effectId,
            PlaySoulDebtEffectPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
