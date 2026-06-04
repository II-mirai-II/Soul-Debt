package net.mirai.souldebt;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.client.SoulDebtClientEvents;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.event.SoulDebtGameplayEvents;
import net.mirai.souldebt.event.SoulDebtMobDropEvents;
import net.mirai.souldebt.event.SoulDebtTraderEvents;
import net.mirai.souldebt.network.SoulDebtNetworking;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SoulDebt.MOD_ID)
public final class SoulDebt {
    public static final String MOD_ID = "souldebt";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public SoulDebt() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(SoulDebt::onConfigLoad);
        modBus.addListener(SoulDebt::onConfigReload);

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SoulDebtConfig.SPEC);
        SoulDebtNetworking.registerMessages();

        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, SoulDebtAttachments::onAttachCapabilities);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, SoulDebtGameplayEvents::onLivingExperienceDrop);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onLivingDeath);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onLivingDrops);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onPlayerClone);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onPlayerRespawn);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onPlayerLogin);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtMobDropEvents::onLivingDrops);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtTraderEvents::onFinalizeSpawn);
        MinecraftForge.EVENT_BUS.addListener(SoulDebtTraderEvents::onItemUseFinish);

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> SoulDebtClientEvents::register);
    }

    private static void onConfigLoad(ModConfigEvent.Loading event) {
        SoulDebtConfig.onConfigEvent(event.getConfig());
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        SoulDebtConfig.onConfigEvent(event.getConfig());
    }
}
