package net.mirai.souldebt.data;

import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.world.item.ItemStack;

public final class SoulDebtRuntimeState {
    public static final Map<UUID, PendingDeathSummary> PENDING_DEATH_SUMMARIES = new ConcurrentHashMap<>();
    public static final Map<UUID, PreDeathState> PRE_DEATH_STATES = new ConcurrentHashMap<>();
    public static final Map<UUID, Integer> CLIENT_LIVES = new ConcurrentHashMap<>();
    public static final Map<UUID, Queue<Integer>> CLIENT_PENDING_EFFECTS = new ConcurrentHashMap<>();
    public static final Map<UUID, HudPulseState> CLIENT_HUD_PULSE = new ConcurrentHashMap<>();

    private SoulDebtRuntimeState() {
    }

    public static void enqueueClientEffect(UUID playerId, int effectId) {
        CLIENT_PENDING_EFFECTS.computeIfAbsent(playerId, ignored -> new ConcurrentLinkedQueue<>()).add(effectId);
    }

    public static Integer pollClientEffect(UUID playerId) {
        Queue<Integer> queue = CLIENT_PENDING_EFFECTS.get(playerId);
        if (queue == null) {
            return null;
        }

        Integer effectId = queue.poll();
        if (queue.isEmpty()) {
            CLIENT_PENDING_EFFECTS.remove(playerId, queue);
        }
        return effectId;
    }

    public record PendingDeathSummary(boolean consumedLife, List<ItemStack> removedStacks, int xpLostPoints) {
    }

    public record PreDeathState(
            List<ItemStack> mainInventory,
            List<ItemStack> armorInventory,
            List<ItemStack> offhandInventory,
            int selectedHotbarSlot,
            int totalExperiencePoints,
            int livesAtDeath
    ) {
    }

    public record HudPulseState(String floatingText, int color, long startMillis, long endMillis) {
    }
}
