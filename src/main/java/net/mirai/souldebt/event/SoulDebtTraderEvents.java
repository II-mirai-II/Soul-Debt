package net.mirai.souldebt.event;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.data.SoulDebtRuntimeState;
import net.mirai.souldebt.network.PlaySoulDebtEffectPayload;
import net.mirai.souldebt.network.SoulDebtNetworking;
import net.mirai.souldebt.util.SoulDebtLifeApple;
import net.mirai.souldebt.util.SoulDebtMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

public final class SoulDebtTraderEvents {
    private SoulDebtTraderEvents() {
    }

    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!SoulDebtConfig.enableLifeAppleOffer()) {
            return;
        }

        if (!(event.getEntity() instanceof WanderingTrader trader)) {
            return;
        }

        MerchantOffers offers = trader.getOffers();
        if (hasLifeAppleOffer(offers)) {
            return;
        }

        ItemStack result = SoulDebtLifeApple.create();
        MerchantOffer offer = new MerchantOffer(
                new ItemCost(Items.EMERALD, SoulDebtConfig.lifeAppleEmeraldCost()),
                result,
                SoulDebtConfig.lifeAppleMaxUses(),
                SoulDebtConfig.lifeAppleXpReward(),
                SoulDebtConfig.lifeApplePriceMultiplier()
        );
        offers.add(offer);
    }

    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        ItemStack stack = event.getItem();
        if (!SoulDebtLifeApple.isMarked(stack) || !hasMaxStoredLives(player)) {
            return;
        }

        event.setCanceled(true);
        event.setDuration(0);

        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            SoulDebtNetworking.syncLives(serverPlayer);
            if (SoulDebtConfig.clientChatMessagesEnabled()) {
                serverPlayer.sendSystemMessage(SoulDebtMessages.lifeAppleFull());
            }
        }
    }

    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack consumed = event.getItem();
        if (!SoulDebtLifeApple.isMarked(consumed)) {
            return;
        }

        int before = SoulDebtAttachments.getLives(player);
        if (before >= SoulDebtConfig.maxStoredLives()) {
            SoulDebtNetworking.syncLives(player);
            if (SoulDebtConfig.clientChatMessagesEnabled()) {
                player.sendSystemMessage(SoulDebtMessages.lifeAppleFull());
            }
            return;
        }

        int updated = SoulDebtAttachments.addLives(player, SoulDebtConfig.lifeAppleLivesGranted());
        int gained = updated - before;
        SoulDebtNetworking.syncLives(player);
        if (gained <= 0) {
            return;
        }

        if (SoulDebtConfig.clientChatMessagesEnabled()) {
            player.sendSystemMessage(SoulDebtMessages.lifeAppleConsumed(gained, updated));
        }
        SoulDebtNetworking.playEffect(player, PlaySoulDebtEffectPayload.PURCHASE_SUCCESS);
    }

    private static boolean hasLifeAppleOffer(MerchantOffers offers) {
        for (MerchantOffer offer : offers) {
            if (isMarkedLifeApple(offer.getResult())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMarkedLifeApple(ItemStack stack) {
        return SoulDebtLifeApple.isMarked(stack);
    }

    private static boolean hasMaxStoredLives(Player player) {
        int lives = player.level().isClientSide
                ? SoulDebtRuntimeState.CLIENT_LIVES.getOrDefault(player.getUUID(), 0)
                : SoulDebtAttachments.getLives(player);
        return lives >= SoulDebtConfig.maxStoredLives();
    }
}
