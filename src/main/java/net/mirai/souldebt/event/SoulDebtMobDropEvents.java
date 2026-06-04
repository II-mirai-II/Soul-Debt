package net.mirai.souldebt.event;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.util.SoulDebtLifeApple;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class SoulDebtMobDropEvents {
    private SoulDebtMobDropEvents() {
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (!SoulDebtConfig.lifeAppleMobDropsEnabled()) {
            return;
        }

        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof Player)) {
            return;
        }

        if (event.getEntity() instanceof Player) {
            return;
        }

        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        SoulDebtConfig.LifeAppleMobDropRule rule = SoulDebtConfig.getLifeAppleMobDropRule(entityId);
        if (rule == null || rule.amount() <= 0 || rule.chancePercent() <= 0.0D) {
            return;
        }

        if (event.getEntity().getRandom().nextDouble() * 100.0D >= rule.chancePercent()) {
            return;
        }

        ItemEntity drop = new ItemEntity(
                event.getEntity().level(),
                event.getEntity().getX(),
                event.getEntity().getY(),
                event.getEntity().getZ(),
                SoulDebtLifeApple.create(rule.amount())
        );
        event.getDrops().add(drop);
    }
}
