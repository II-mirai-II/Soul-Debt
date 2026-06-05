package net.mirai.souldebt.util;

import java.util.List;
import net.mirai.souldebt.config.SoulDebtConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class SoulDebtMessages {
    private SoulDebtMessages() {
    }

    public static Component lifeAppleConsumed(int grantedLives, int currentLives) {
        return Component.translatable("chat.souldebt.life_apple_consumed", grantedLives, currentLives)
                .withStyle(ChatFormatting.GREEN);
    }

    public static Component lifeAppleFull() {
        return Component.translatable("chat.souldebt.life_apple_full")
                .withStyle(ChatFormatting.YELLOW);
    }

    public static Component deathHeader(boolean consumedLife, boolean removedItems, boolean lostXp, int livesLeft) {
        if (consumedLife) {
            return Component.translatable("chat.souldebt.death_life_consumed", livesLeft)
                    .withStyle(ChatFormatting.GREEN);
        }

        if (removedItems && lostXp) {
            return Component.translatable("chat.souldebt.death_items_and_xp_sacrificed")
                    .withStyle(ChatFormatting.RED);
        }

        if (removedItems) {
            return Component.translatable("chat.souldebt.death_items_sacrificed")
                    .withStyle(ChatFormatting.RED);
        }

        if (lostXp) {
            return Component.translatable("chat.souldebt.death_xp_sacrificed")
                .withStyle(ChatFormatting.RED);
        }

        return Component.translatable("chat.souldebt.death_no_penalty")
                .withStyle(ChatFormatting.YELLOW);
    }

    public static Component noDeletableItems() {
        return Component.translatable("chat.souldebt.no_eligible_items")
                .withStyle(ChatFormatting.YELLOW);
    }

    public static Component removedItem(ItemStack stack) {
        return Component.literal("  \u2022 ").withStyle(ChatFormatting.DARK_GRAY)
                .append(stack.getHoverName().copy().withStyle(ChatFormatting.GOLD))
                .append(Component.literal(" x" + stack.getCount()).withStyle(ChatFormatting.GRAY));
    }

    public static Component xpLost(int xpLostPoints) {
        return Component.translatable("chat.souldebt.xp_lost", xpLostPoints)
                .withStyle(ChatFormatting.DARK_RED);
    }

    public static void sendDeathSummary(
            net.minecraft.server.level.ServerPlayer player,
            boolean consumedLife,
            List<ItemStack> removed,
            int xpLostPoints,
            int livesLeft
    ) {
        if (!SoulDebtConfig.clientChatMessagesEnabled()) {
            return;
        }

        boolean removedItems = !removed.isEmpty();
        boolean lostXp = xpLostPoints > 0;
        player.sendSystemMessage(deathHeader(consumedLife, removedItems, lostXp, livesLeft));

        if (!consumedLife) {
            if (!removedItems && lostXp) {
                player.sendSystemMessage(noDeletableItems());
            } else if (removedItems) {
                player.sendSystemMessage(Component.translatable("chat.souldebt.items_removed_header")
                        .withStyle(ChatFormatting.DARK_RED));
                for (ItemStack stack : removed) {
                    player.sendSystemMessage(removedItem(stack));
                }
            }

            if (lostXp) {
                player.sendSystemMessage(xpLost(xpLostPoints));
            }
        }
    }
}
