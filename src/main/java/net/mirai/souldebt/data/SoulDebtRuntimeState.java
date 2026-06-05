package net.mirai.souldebt.data;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.ItemStack;

public final class SoulDebtRuntimeState {
    public static final Map<UUID, PendingDeathSummary> PENDING_DEATH_SUMMARIES = new ConcurrentHashMap<>();
    public static final Map<UUID, PreDeathState> PRE_DEATH_STATES = new ConcurrentHashMap<>();
    public static final Map<UUID, Integer> CLIENT_LIVES = new ConcurrentHashMap<>();
    public static final Map<UUID, Integer> CLIENT_PENDING_EFFECTS = new ConcurrentHashMap<>();
    public static final Map<UUID, HudPulseState> CLIENT_HUD_PULSE = new ConcurrentHashMap<>();
    public static final Map<UUID, LifeBarState> CLIENT_LIFE_BAR = new ConcurrentHashMap<>();

    private SoulDebtRuntimeState() {
    }

    public record PendingDeathSummary(boolean consumedLife, List<ItemStack> removedStacks, int xpLostPoints) {
    }

    public record PreDeathState(
            List<ItemStack> mainInventory,
            List<ItemStack> armorInventory,
            List<ItemStack> offhandInventory,
            int selectedHotbarSlot,
            int totalExperiencePoints
    ) {
    }

    public record HudPulseState(String floatingText, int color, long startMillis, long endMillis) {
    }

    public record LifeBarState(int previousLives, int currentLives, long changedMillis) {
    }
}
