package net.mirai.souldebt.client;

import net.minecraftforge.common.MinecraftForge;

public final class SoulDebtClientEvents {
    private SoulDebtClientEvents() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(SoulDebtHudEvents::onRenderGui);
    }
}
