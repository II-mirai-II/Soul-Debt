package net.mirai.souldebt;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.client.SoulDebtHudEvents;
import net.mirai.souldebt.data.SoulDebtAttachments;
import net.mirai.souldebt.event.SoulDebtGameplayEvents;
import net.mirai.souldebt.event.SoulDebtMobDropEvents;
import net.mirai.souldebt.event.SoulDebtTraderEvents;
import net.mirai.souldebt.network.SoulDebtNetworking;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SoulDebt.MOD_ID)
public final class SoulDebt {
    public static final String MOD_ID = "souldebt";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public SoulDebt(IEventBus modBus, ModContainer container) {
        SoulDebtAttachments.register(modBus);
        modBus.addListener(SoulDebtNetworking::registerPayloads);
        modBus.addListener(SoulDebt::onConfigLoad);
        modBus.addListener(SoulDebt::onConfigReload);

        container.registerConfig(ModConfig.Type.SERVER, SoulDebtConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, SoulDebtGameplayEvents::onLivingExperienceDrop);
        NeoForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onPlayerClone);
        NeoForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(SoulDebtGameplayEvents::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(SoulDebtMobDropEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(SoulDebtTraderEvents::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(SoulDebtTraderEvents::onItemUseStart);
        NeoForge.EVENT_BUS.addListener(SoulDebtTraderEvents::onItemUseFinish);

        if (FMLEnvironment.dist.isClient()) {
            modBus.addListener(SoulDebtHudEvents::registerGuiLayers);
        }
    }

    private static void onConfigLoad(ModConfigEvent.Loading event) {
        SoulDebtConfig.onConfigEvent(event.getConfig());
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        SoulDebtConfig.onConfigEvent(event.getConfig());
    }
}
