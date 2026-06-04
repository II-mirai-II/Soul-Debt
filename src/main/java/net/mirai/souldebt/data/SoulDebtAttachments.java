package net.mirai.souldebt.data;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.mirai.souldebt.SoulDebt;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class SoulDebtAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SoulDebt.MOD_ID);

    public static final Supplier<AttachmentType<Integer>> LIVES = ATTACHMENTS.register(
            "lives",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build()
    );

    private SoulDebtAttachments() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    public static int getLives(Player player) {
        return player.getData(LIVES.get());
    }

    public static void setLives(Player player, int lives) {
        player.setData(LIVES.get(), Math.max(0, lives));
    }

    public static int addLives(Player player, int amount, int maxLives) {
        int current = getLives(player);
        int updated = Math.min(maxLives, Math.max(0, current + amount));
        setLives(player, updated);
        return updated;
    }

    public static boolean consumeLife(Player player) {
        int current = getLives(player);
        if (current <= 0) {
            return false;
        }

        setLives(player, current - 1);
        return true;
    }
}
