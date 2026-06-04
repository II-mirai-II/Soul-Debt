package net.mirai.souldebt.event;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.network.PlaySoulDebtEffectPayload;
import net.mirai.souldebt.network.SoulDebtNetworking;
import net.mirai.souldebt.util.SoulDebtLifeApple;
import net.mirai.souldebt.util.SoulDebtMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;

public final class SoulDebtTraderEvents {
    private SoulDebtTraderEvents() {
    }

    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!SoulDebtConfig.enableLifeAppleOffer()) {
            return;
        }

        Mob mob = event.getEntity();
        if (!(mob instanceof WanderingTrader trader)) {
            return;
        }

        MerchantOffers offers = trader.getOffers();
        if (hasLifeAppleOffer(offers)) {
            return;
        }

        ItemStack result = SoulDebtLifeApple.create();
        MerchantOffer offer = new MerchantOffer(
                new ItemStack(Items.EMERALD, SoulDebtConfig.lifeAppleEmeraldCost()),
                result,
                SoulDebtConfig.lifeAppleMaxUses(),
                SoulDebtConfig.lifeAppleXpReward(),
                SoulDebtConfig.lifeApplePriceMultiplier()
        );
        offers.add(offer);
    }

    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack consumed = event.getItem();
        if (!SoulDebtLifeApple.isMarked(consumed)) {
            return;
        }

        int maxLives = SoulDebtConfig.getMaxLives();
        int updated = SoulDebtAttachments.addLives(player, SoulDebtConfig.lifeAppleLivesGranted(), maxLives);
        SoulDebtNetworking.syncLives(player);
        player.sendSystemMessage(SoulDebtMessages.lifeAppleConsumed(SoulDebtConfig.lifeAppleLivesGranted(), updated));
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
}
