package net.mirai.souldebt.data;

import net.mirai.souldebt.SoulDebt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.event.AttachCapabilitiesEvent;

public final class SoulDebtAttachments {
    public static final Capability<ISoulDebtLives> LIVES_CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private static final ResourceLocation LIVES_ID = new ResourceLocation(SoulDebt.MOD_ID, "lives");

    private SoulDebtAttachments() {
    }

    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) {
            return;
        }

        SoulDebtLivesProvider provider = new SoulDebtLivesProvider();
        event.addCapability(LIVES_ID, provider);
        event.addListener(provider::invalidate);
    }

    public static int getLives(Player player) {
        return player.getCapability(LIVES_CAPABILITY).map(ISoulDebtLives::getLives).orElse(0);
    }

    public static void setLives(Player player, int lives) {
        player.getCapability(LIVES_CAPABILITY).ifPresent(data -> data.setLives(lives));
    }

    public static void copyLives(Player from, Player to) {
        setLives(to, getLives(from));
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
