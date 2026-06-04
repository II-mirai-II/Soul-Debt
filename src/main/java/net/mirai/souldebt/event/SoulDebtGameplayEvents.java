package net.mirai.souldebt.event;

import java.util.ArrayList;
import java.util.List;
import net.mirai.souldebt.SoulDebt;
import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.data.SoulDebtRuntimeState;
import net.mirai.souldebt.network.PlaySoulDebtEffectPayload;
import net.mirai.souldebt.network.SoulDebtNetworking;
import net.mirai.souldebt.util.SoulDebtMessages;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public final class SoulDebtGameplayEvents {
    private SoulDebtGameplayEvents() {
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        SoulDebtRuntimeState.PRE_DEATH_STATES.put(player.getUUID(), capturePreDeathState(player));
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }

        // We always keep inventory through clone-copy logic, so drops must be removed.
        event.getDrops().clear();
    }

    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }

        if (!SoulDebtConfig.blockPlayerXpOrbDropOnDeath()) {
            return;
        }

        // Never spawn XP orbs on player death; Soul Debt manages XP server-side.
        event.setDroppedExperience(0);
        event.setCanceled(true);
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }

        if (!(event.getOriginal() instanceof ServerPlayer original) || !(event.getEntity() instanceof ServerPlayer revived)) {
            return;
        }

        SoulDebtRuntimeState.PreDeathState preDeathState = SoulDebtRuntimeState.PRE_DEATH_STATES.remove(revived.getUUID());

        if (preDeathState == null) {
            restorePreDeathState(revived, original, null);
            original.reviveCaps();
            try {
                SoulDebtAttachments.copyLives(original, revived);
            } finally {
                original.invalidateCaps();
            }
            SoulDebtNetworking.syncLives(revived);
            SoulDebt.LOGGER.warn(
                    "Missing pre-death snapshot for {}; skipped destructive Soul Debt penalties.",
                    revived.getGameProfile().getName()
            );
            return;
        }

        if (!SoulDebtConfig.allowCreativePunishment() && original.isCreative()) {
            restorePreDeathState(revived, original, preDeathState);
            SoulDebtAttachments.setLives(revived, preDeathState.livesAtDeath());
            SoulDebtNetworking.syncLives(revived);
            return;
        }

        if (!SoulDebtConfig.allowSpectatorPunishment() && original.isSpectator()) {
            restorePreDeathState(revived, original, preDeathState);
            SoulDebtAttachments.setLives(revived, preDeathState.livesAtDeath());
            SoulDebtNetworking.syncLives(revived);
            return;
        }

        int lives = preDeathState.livesAtDeath();
        boolean consumedLife = false;
        List<ItemStack> removedStacks = new ArrayList<>();
        int xpLostPoints = 0;
        int livesConsumedPerDeath = SoulDebtConfig.livesConsumedPerDeath();

        restorePreDeathState(revived, original, preDeathState);

        if (lives >= livesConsumedPerDeath) {
            consumedLife = true;
            lives -= livesConsumedPerDeath;
        } else {
            removedStacks = removeRandomSlots(revived, SoulDebtConfig.getItemsRemovedPerDeath(), SoulDebtConfig.removeWholeStack());
            xpLostPoints = applyXpLossPenalty(revived);
        }

        SoulDebtAttachments.setLives(revived, lives);
        SoulDebtRuntimeState.PENDING_DEATH_SUMMARIES.put(
                revived.getUUID(),
                new SoulDebtRuntimeState.PendingDeathSummary(consumedLife, removedStacks, xpLostPoints)
        );
        SoulDebtNetworking.syncLives(revived);
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }

        SoulDebtRuntimeState.PendingDeathSummary summary =
                SoulDebtRuntimeState.PENDING_DEATH_SUMMARIES.remove(serverPlayer.getUUID());
        if (summary != null) {
            SoulDebtMessages.sendDeathSummary(
                    serverPlayer,
                    summary.consumedLife(),
                    summary.removedStacks(),
                    summary.xpLostPoints(),
                    SoulDebtAttachments.getLives(serverPlayer)
            );

            if (summary.consumedLife()) {
                SoulDebtNetworking.playEffect(serverPlayer, PlaySoulDebtEffectPayload.LIFE_CONSUMED);
            } else {
                if (!summary.removedStacks().isEmpty()) {
                    SoulDebtNetworking.playEffect(serverPlayer, PlaySoulDebtEffectPayload.ITEMS_LOST);
                }
                if (summary.xpLostPoints() > 0) {
                    SoulDebtNetworking.playEffect(serverPlayer, PlaySoulDebtEffectPayload.XP_LOST);
                }
            }
        }

        SoulDebtNetworking.syncLives(serverPlayer);
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }

        SoulDebtNetworking.syncLives(serverPlayer);
    }

    private static SoulDebtRuntimeState.PreDeathState capturePreDeathState(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        return new SoulDebtRuntimeState.PreDeathState(
                snapshotList(inventory.items),
                snapshotList(inventory.armor),
                snapshotList(inventory.offhand),
                inventory.selected,
                player.totalExperience,
                SoulDebtAttachments.getLives(player)
        );
    }

    private static List<ItemStack> snapshotList(NonNullList<ItemStack> source) {
        List<ItemStack> snapshot = new ArrayList<>(source.size());
        for (ItemStack stack : source) {
            snapshot.add(stack.copy());
        }
        return snapshot;
    }

    private static void restorePreDeathState(
            ServerPlayer revived,
            ServerPlayer original,
            SoulDebtRuntimeState.PreDeathState preDeathState
    ) {
        if (preDeathState == null) {
            SoulDebt.LOGGER.warn(
                    "Missing pre-death snapshot for {}; using clone fallback state.",
                    revived.getGameProfile().getName()
            );
            copyInventory(original, revived);
            restoreTotalExperience(revived, original.totalExperience);
            return;
        }

        Inventory revivedInventory = revived.getInventory();
        copySnapshotList(preDeathState.mainInventory(), revivedInventory.items);
        copySnapshotList(preDeathState.armorInventory(), revivedInventory.armor);
        copySnapshotList(preDeathState.offhandInventory(), revivedInventory.offhand);
        revivedInventory.selected = Math.max(0, Math.min(preDeathState.selectedHotbarSlot(), 8));
        restoredInventoryChanged(revivedInventory);
        restoreTotalExperience(revived, preDeathState.totalExperiencePoints());
    }

    private static void copyInventory(ServerPlayer from, ServerPlayer to) {
        Inventory fromInv = from.getInventory();
        Inventory toInv = to.getInventory();

        copyList(fromInv.items, toInv.items);
        copyList(fromInv.armor, toInv.armor);
        copyList(fromInv.offhand, toInv.offhand);
        toInv.selected = fromInv.selected;
        toInv.setChanged();
    }

    private static void copySnapshotList(List<ItemStack> from, NonNullList<ItemStack> to) {
        int limit = Math.min(from.size(), to.size());
        for (int i = 0; i < limit; i++) {
            to.set(i, from.get(i).copy());
        }
        for (int i = limit; i < to.size(); i++) {
            to.set(i, ItemStack.EMPTY);
        }
    }

    private static void restoredInventoryChanged(Inventory inventory) {
        inventory.setChanged();
    }

    private static void restoreTotalExperience(ServerPlayer player, int totalExperiencePoints) {
        player.experienceLevel = 0;
        player.experienceProgress = 0.0F;
        player.totalExperience = 0;

        if (totalExperiencePoints > 0) {
            player.giveExperiencePoints(totalExperiencePoints);
        }
    }

    private static void copyList(NonNullList<ItemStack> from, NonNullList<ItemStack> to) {
        int limit = Math.min(from.size(), to.size());
        for (int i = 0; i < limit; i++) {
            to.set(i, from.get(i).copy());
        }
    }

    private static List<ItemStack> removeRandomSlots(ServerPlayer player, int count, boolean removeWholeStack) {
        List<SlotRef> candidates = getEligibleSlots(player.getInventory());
        List<ItemStack> removed = new ArrayList<>();

        if (candidates.isEmpty()) {
            return removed;
        }

        RandomSource random = player.getRandom();
        int removals = Math.min(count, candidates.size());

        for (int i = 0; i < removals; i++) {
            int pick = random.nextInt(candidates.size());
            SlotRef slot = candidates.remove(pick);
            ItemStack current = slot.stacks().get(slot.index());
            if (current.isEmpty()) {
                continue;
            }

            if (removeWholeStack) {
                removed.add(current.copy());
                slot.stacks().set(slot.index(), ItemStack.EMPTY);
            } else {
                ItemStack one = current.copyWithCount(1);
                removed.add(one);
                current.shrink(1);
                if (current.isEmpty()) {
                    slot.stacks().set(slot.index(), ItemStack.EMPTY);
                }
            }
        }

        player.getInventory().setChanged();
        return removed;
    }

    private static List<SlotRef> getEligibleSlots(Inventory inventory) {
        List<SlotRef> slots = new ArrayList<>();
        addEligible(slots, inventory.items);
        addEligible(slots, inventory.armor);
        addEligible(slots, inventory.offhand);
        return slots;
    }

    private static int applyXpLossPenalty(ServerPlayer player) {
        if (!SoulDebtConfig.enableXpLossOnItemPenalty()) {
            return 0;
        }

        int percent = SoulDebtConfig.xpLossPercentOnItemPenalty();
        if (percent <= 0) {
            return 0;
        }

        int before = player.totalExperience;
        if (before <= 0) {
            return 0;
        }

        int toLose = (int) Math.floor((before * (double) percent) / 100.0D);
        if (toLose <= 0) {
            return 0;
        }

        player.giveExperiencePoints(-toLose);
        return Math.max(0, before - player.totalExperience);
    }

    private static void addEligible(List<SlotRef> slots, NonNullList<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = list.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (SoulDebtConfig.isItemProtected(stack)) {
                continue;
            }
            slots.add(new SlotRef(list, i));
        }
    }

    private record SlotRef(NonNullList<ItemStack> stacks, int index) {
    }
}
