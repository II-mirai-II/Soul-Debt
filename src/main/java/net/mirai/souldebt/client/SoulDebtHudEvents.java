package net.mirai.souldebt.client;

import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtRuntimeState;
import net.mirai.souldebt.network.PlaySoulDebtEffectPayload;
import net.minecraft.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.GameType;
import net.minecraftforge.client.event.RenderGuiEvent;

public final class SoulDebtHudEvents {
    private SoulDebtHudEvents() {
    }

    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        if (canStartQueuedEffect(minecraft)) {
            Integer pendingEffect = SoulDebtRuntimeState.pollClientEffect(minecraft.player.getUUID());
            if (pendingEffect != null) {
                applyEffect(minecraft, pendingEffect);
            }
        }

        if (!canRenderHud(minecraft)) {
            return;
        }

        int lives = SoulDebtRuntimeState.CLIENT_LIVES.getOrDefault(minecraft.player.getUUID(), 0);
        int color = getHudColor(minecraft);
        String text = "\u2764x" + lives;
        int x = minecraft.getWindow().getGuiScaledWidth() / 2
            + SoulDebtConfig.hudBaseOffsetX()
            + SoulDebtConfig.hudOffsetX();
        int y = minecraft.getWindow().getGuiScaledHeight()
            + SoulDebtConfig.hudBaseOffsetY()
            + SoulDebtConfig.hudOffsetY();

        event.getGuiGraphics().drawString(
                minecraft.font,
                Component.literal(text).withStyle(ChatFormatting.AQUA),
                x,
                y,
                color,
                true
        );

        renderFloatingText(minecraft, event, x, y);
    }

    private static boolean canStartQueuedEffect(Minecraft minecraft) {
        SoulDebtRuntimeState.HudPulseState pulse = SoulDebtRuntimeState.CLIENT_HUD_PULSE.get(minecraft.player.getUUID());
        return pulse == null || Util.getMillis() > pulse.endMillis();
    }

    private static boolean canRenderHud(Minecraft minecraft) {
        if (!SoulDebtConfig.showHud() || minecraft.options.hideGui || minecraft.player == null) {
            return false;
        }

        if (minecraft.player.isCreative() || minecraft.player.isSpectator()) {
            return false;
        }

        if (minecraft.gameMode == null) {
            return true;
        }

        GameType mode = minecraft.gameMode.getPlayerMode();
        return mode != GameType.CREATIVE && mode != GameType.SPECTATOR;
    }

    private static int getHudColor(Minecraft minecraft) {
        if (!SoulDebtConfig.showHudPulseOnEffects()) {
            return SoulDebtConfig.effectColorDefault();
        }

        SoulDebtRuntimeState.HudPulseState pulse = SoulDebtRuntimeState.CLIENT_HUD_PULSE.get(minecraft.player.getUUID());
        if (pulse == null) {
            return SoulDebtConfig.effectColorDefault();
        }

        long now = Util.getMillis();
        if (now > pulse.endMillis()) {
            SoulDebtRuntimeState.CLIENT_HUD_PULSE.remove(minecraft.player.getUUID());
            return SoulDebtConfig.effectColorDefault();
        }

        return pulse.color();
    }

    private static void renderFloatingText(Minecraft minecraft, RenderGuiEvent.Post event, int baseX, int baseY) {
        if (!SoulDebtConfig.showHudFloatingText()) {
            return;
        }

        SoulDebtRuntimeState.HudPulseState pulse = SoulDebtRuntimeState.CLIENT_HUD_PULSE.get(minecraft.player.getUUID());
        if (pulse == null || pulse.floatingText().isEmpty()) {
            return;
        }

        long now = Util.getMillis();
        if (now > pulse.endMillis()) {
            return;
        }

        float progress = (float) (now - pulse.startMillis()) / (float) (pulse.endMillis() - pulse.startMillis());
        int rise = (int) (progress * SoulDebtConfig.hudFloatingTextRisePixels());

        event.getGuiGraphics().drawString(
                minecraft.font,
                Component.literal(pulse.floatingText()),
            baseX + SoulDebtConfig.hudFloatingTextOffsetX(),
            baseY + SoulDebtConfig.hudFloatingTextOffsetY() - rise,
                pulse.color(),
                true
        );
    }

    private static void applyEffect(Minecraft minecraft, int effectId) {
        if (!SoulDebtConfig.effectsEnabled() || minecraft.player == null) {
            return;
        }

        switch (effectId) {
            case PlaySoulDebtEffectPayload.PURCHASE_SUCCESS -> {
            pulseHud(
                minecraft,
                Component.translatable("hud.souldebt.purchase_success").getString(),
                SoulDebtConfig.effectColorPurchaseSuccess()
            );
            playSound(
                minecraft,
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoulDebtConfig.purchaseSuccessSoundVolume(),
                SoulDebtConfig.purchaseSuccessSoundPitch()
            );
            spawnParticles(minecraft, ParticleTypes.HAPPY_VILLAGER, SoulDebtConfig.purchaseSuccessParticleCount());
            }
            case PlaySoulDebtEffectPayload.PURCHASE_FAILED -> {
            pulseHud(
                minecraft,
                Component.translatable("hud.souldebt.purchase_failed").getString(),
                SoulDebtConfig.effectColorPurchaseFailed()
            );
            playSound(
                minecraft,
                SoundEvents.VILLAGER_NO,
                SoulDebtConfig.purchaseFailedSoundVolume(),
                SoulDebtConfig.purchaseFailedSoundPitch()
            );
            spawnParticles(minecraft, ParticleTypes.SMOKE, SoulDebtConfig.purchaseFailedParticleCount());
            }
            case PlaySoulDebtEffectPayload.LIFE_CONSUMED -> {
            pulseHud(
                minecraft,
                Component.translatable("hud.souldebt.life_consumed").getString(),
                SoulDebtConfig.effectColorLifeConsumed()
            );
            playSound(
                minecraft,
                SoundEvents.TOTEM_USE,
                SoulDebtConfig.lifeConsumedSoundVolume(),
                SoulDebtConfig.lifeConsumedSoundPitch()
            );
            spawnParticles(minecraft, ParticleTypes.TOTEM_OF_UNDYING, SoulDebtConfig.lifeConsumedParticleCount());
            }
            case PlaySoulDebtEffectPayload.ITEMS_LOST -> {
            pulseHud(
                minecraft,
                Component.translatable("hud.souldebt.items_lost").getString(),
                SoulDebtConfig.effectColorItemsLost()
            );
            playSound(
                minecraft,
                SoundEvents.BLAZE_HURT,
                SoulDebtConfig.itemsLostSoundVolume(),
                SoulDebtConfig.itemsLostSoundPitch()
            );
            spawnParticles(minecraft, ParticleTypes.CRIT, SoulDebtConfig.itemsLostParticleCount());
            }
            case PlaySoulDebtEffectPayload.XP_LOST -> {
            pulseHud(
                minecraft,
                Component.translatable("hud.souldebt.xp_lost").getString(),
                SoulDebtConfig.effectColorItemsLost()
            );
            playSound(
                minecraft,
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoulDebtConfig.itemsLostSoundVolume(),
                SoulDebtConfig.itemsLostSoundPitch()
            );
            spawnParticles(minecraft, ParticleTypes.ENCHANT, SoulDebtConfig.itemsLostParticleCount());
            }
            default -> {
            }
        }
    }

    private static void pulseHud(Minecraft minecraft, String floatingText, int color) {
        if (!SoulDebtConfig.showHudPulseOnEffects() && !SoulDebtConfig.showHudFloatingText()) {
            return;
        }

        long start = Util.getMillis();
        SoulDebtRuntimeState.CLIENT_HUD_PULSE.put(
                minecraft.player.getUUID(),
            new SoulDebtRuntimeState.HudPulseState(
                floatingText,
                color,
                start,
                start + SoulDebtConfig.effectPulseDurationMs()
            )
        );
    }

    private static void playSound(Minecraft minecraft, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (!SoulDebtConfig.playEffectSounds() || minecraft.player == null) {
            return;
        }

        minecraft.player.playSound(sound, volume, pitch);
    }

    private static void spawnParticles(Minecraft minecraft, net.minecraft.core.particles.ParticleOptions particle, int count) {
        if (!SoulDebtConfig.playEffectParticles() || minecraft.level == null || minecraft.player == null) {
            return;
        }

        for (int i = 0; i < count; i++) {
            double dx = (minecraft.player.getRandom().nextDouble() - 0.5D) * 0.25D;
            double dy = minecraft.player.getRandom().nextDouble() * 0.15D;
            double dz = (minecraft.player.getRandom().nextDouble() - 0.5D) * 0.25D;
            minecraft.level.addParticle(
                    particle,
                    minecraft.player.getX(),
                    minecraft.player.getY() + 1.0D,
                    minecraft.player.getZ(),
                    dx,
                    dy,
                    dz
            );
        }
    }
}
