package net.mirai.souldebt.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.mirai.souldebt.SoulDebt;
import net.mirai.souldebt.config.SoulDebtConfig;
import net.mirai.souldebt.data.SoulDebtRuntimeState;
import net.mirai.souldebt.network.PlaySoulDebtEffectPayload;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class SoulDebtHudEvents {
    private static final int HEART_COUNT = SoulDebtConfig.MAX_STORED_LIVES;
    private static final int HEART_SIZE = 9;
    private static final int HEART_STEP = 8;
    private static final int BAR_WIDTH = HEART_SIZE + (HEART_STEP * (HEART_COUNT - 1));
    private static final int PLAYER_HEALTH_LEFT_OFFSET = 91;
    private static final int HEART_ANIMATION_MS = 650;
    private static final int LOW_HEALTH_SHAKE_THRESHOLD = 4;
    private static final int REGENERATION_JUMP_PIXELS = 2;
    private static final long VANILLA_HEART_SHAKE_SEED_MULTIPLIER = 312871L;
    private static final ResourceLocation HEART_BORDER =
            ResourceLocation.fromNamespaceAndPath(SoulDebt.MOD_ID, "hud/heart/border");
    private static final ResourceLocation HEART_BORDER_BLINKING =
            ResourceLocation.fromNamespaceAndPath(SoulDebt.MOD_ID, "hud/heart/border_blinking");

    private SoulDebtHudEvents() {
    }

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.wrapLayer(VanillaGuiLayers.PLAYER_HEALTH, vanillaLayer -> (guiGraphics, deltaTracker) -> {
            Minecraft minecraft = Minecraft.getInstance();
            int baseX = playerHealthStartX(minecraft.getWindow().getGuiScaledWidth())
                    + SoulDebtConfig.hudOffsetX();
            int baseY = playerHealthTopY(minecraft, minecraft.getWindow().getGuiScaledHeight())
                    + SoulDebtConfig.hudOffsetY();

            processPendingEffect(minecraft);
            vanillaLayer.render(guiGraphics, deltaTracker);

            if (!canRenderHud(minecraft)) {
                return;
            }

            int lives = clampLives(SoulDebtRuntimeState.CLIENT_LIVES.getOrDefault(minecraft.player.getUUID(), 0));
            boolean pulseActive = hasActiveHudPulse(minecraft);

            updateLifeBarState(minecraft, lives);
            renderSoulLifeBorders(minecraft, guiGraphics, baseX, baseY, lives, pulseActive);
            renderFloatingText(minecraft, guiGraphics, baseX, baseY);
        });
    }

    private static void processPendingEffect(Minecraft minecraft) {
        if (minecraft.player == null) {
            return;
        }

        Integer pendingEffect = SoulDebtRuntimeState.CLIENT_PENDING_EFFECTS.remove(minecraft.player.getUUID());
        if (pendingEffect != null) {
            applyEffect(minecraft, pendingEffect);
        }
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

    private static boolean hasActiveHudPulse(Minecraft minecraft) {
        SoulDebtRuntimeState.HudPulseState pulse = SoulDebtRuntimeState.CLIENT_HUD_PULSE.get(minecraft.player.getUUID());
        if (pulse == null) {
            return false;
        }

        long now = Util.getMillis();
        if (now > pulse.endMillis()) {
            SoulDebtRuntimeState.CLIENT_HUD_PULSE.remove(minecraft.player.getUUID());
            return false;
        }

        return true;
    }

    private static void updateLifeBarState(Minecraft minecraft, int lives) {
        SoulDebtRuntimeState.LifeBarState state =
                SoulDebtRuntimeState.CLIENT_LIFE_BAR.get(minecraft.player.getUUID());
        long now = Util.getMillis();

        if (state == null) {
            SoulDebtRuntimeState.CLIENT_LIFE_BAR.put(
                    minecraft.player.getUUID(),
                    new SoulDebtRuntimeState.LifeBarState(lives, lives, now - HEART_ANIMATION_MS)
            );
            return;
        }

        if (state.currentLives() != lives) {
            SoulDebtRuntimeState.CLIENT_LIFE_BAR.put(
                    minecraft.player.getUUID(),
                    new SoulDebtRuntimeState.LifeBarState(state.currentLives(), lives, now)
            );
        }
    }

    private static void renderSoulLifeBorders(
            Minecraft minecraft,
            GuiGraphics guiGraphics,
            int baseX,
            int baseY,
            int lives,
            boolean pulseActive
    ) {
        SoulDebtRuntimeState.LifeBarState state =
                SoulDebtRuntimeState.CLIENT_LIFE_BAR.get(minecraft.player.getUUID());
        long now = Util.getMillis();
        int rowHeight = heartRowHeight(minecraft.player);
        int regenerationHeartIndex = regenerationHeartIndex(minecraft);
        RenderSystem.enableBlend();

        for (int i = 0; i < HEART_COUNT; i++) {
            if (i >= lives) {
                continue;
            }

            boolean changed = state != null
                    && now - state.changedMillis() <= HEART_ANIMATION_MS
                    && isChangedHeart(i, state.previousLives(), state.currentLives());
            float progress = state == null
                    ? 1.0F
                    : Math.min(1.0F, Math.max(0.0F, (now - state.changedMillis()) / (float) HEART_ANIMATION_MS));
            float bounce = changed ? (float) Math.sin(progress * Math.PI) : 0.0F;
            float scale = changed ? 1.0F + (0.08F * bounce) : 1.0F;
            float alpha = pulseActive || changed ? 1.0F : 0.88F;
            ResourceLocation borderSprite = pulseActive || changed ? HEART_BORDER_BLINKING : HEART_BORDER;
            int heartX = baseX + ((i % HEART_COUNT) * HEART_STEP);
            int heartY = baseY - ((i / HEART_COUNT) * rowHeight) + lowHealthShakeOffset(minecraft, i);
            if (i == regenerationHeartIndex) {
                heartY -= REGENERATION_JUMP_PIXELS;
            }

            renderHeartSprite(guiGraphics, borderSprite, heartX, heartY, alpha, scale);
        }

        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static void renderHeartSprite(
            GuiGraphics guiGraphics,
            ResourceLocation sprite,
            int x,
            int y,
            float alpha,
            float scale
    ) {
        if (scale <= 1.001F) {
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
            guiGraphics.blitSprite(sprite, x, y, HEART_SIZE, HEART_SIZE);
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            return;
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x + (HEART_SIZE / 2.0F), y + (HEART_SIZE / 2.0F), 0.0F);
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        guiGraphics.blitSprite(
                sprite,
                Math.round(-(HEART_SIZE / 2.0F)),
                Math.round(-(HEART_SIZE / 2.0F)),
                HEART_SIZE,
                HEART_SIZE
        );
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.pose().popPose();
    }

    private static boolean isChangedHeart(int index, int previousLives, int currentLives) {
        int lower = Math.min(previousLives, currentLives);
        int upper = Math.max(previousLives, currentLives);
        return index >= lower && index < upper;
    }

    private static int heartRowHeight(Player player) {
        int totalSlots = normalHeartSlots(player) + absorptionHeartSlots(player);
        int rows = Math.max(1, Mth.ceil(totalSlots / (float) HEART_COUNT));
        return Math.max(HEART_SIZE + 1 - (rows - 2), 3);
    }

    private static int lowHealthShakeOffset(Minecraft minecraft, int heartIndex) {
        if (minecraft.player == null || Mth.ceil(minecraft.player.getHealth()) > LOW_HEALTH_SHAKE_THRESHOLD) {
            return 0;
        }

        int totalSlots = normalHeartSlots(minecraft.player) + absorptionHeartSlots(minecraft.player);
        RandomSource random = RandomSource.create(minecraft.gui.getGuiTicks() * VANILLA_HEART_SHAKE_SEED_MULTIPLIER);
        int offset = 0;
        for (int slot = totalSlots - 1; slot >= heartIndex; slot--) {
            offset = random.nextInt(2);
        }
        return offset;
    }

    private static int regenerationHeartIndex(Minecraft minecraft) {
        if (minecraft.player == null || !minecraft.player.hasEffect(MobEffects.REGENERATION)) {
            return -1;
        }

        int normalSlots = normalHeartSlots(minecraft.player);
        if (normalSlots <= 0) {
            return -1;
        }

        int index = minecraft.gui.getGuiTicks() % normalSlots;
        return index < HEART_COUNT ? index : -1;
    }

    private static int normalHeartSlots(Player player) {
        return Math.max(HEART_COUNT, Mth.ceil(player.getMaxHealth() / 2.0F));
    }

    private static int absorptionHeartSlots(Player player) {
        return Mth.ceil(player.getAbsorptionAmount() / 2.0F);
    }

    private static void renderFloatingText(Minecraft minecraft, GuiGraphics guiGraphics, int baseX, int baseY) {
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

        float progress = Math.min(
                1.0F,
                Math.max(0.0F, (float) (now - pulse.startMillis()) / (float) (pulse.endMillis() - pulse.startMillis()))
        );
        float eased = easeOutCubic(progress);
        int rise = (int) (eased * SoulDebtConfig.hudFloatingTextRisePixels());
        String text = pulse.floatingText();
        int textX = baseX + (BAR_WIDTH / 2) - (minecraft.font.width(text) / 2);

        guiGraphics.drawString(
                minecraft.font,
                Component.literal(text),
                textX + SoulDebtConfig.hudFloatingTextOffsetX(),
                baseY + SoulDebtConfig.hudFloatingTextOffsetY() - rise,
                applyAlpha(pulse.color(), 1.0F - progress),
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
                        SoulDebtConfig.effectColorXpLost()
                );
                playSound(
                        minecraft,
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoulDebtConfig.xpLostSoundVolume(),
                        SoulDebtConfig.xpLostSoundPitch()
                );
                spawnParticles(minecraft, ParticleTypes.ENCHANT, SoulDebtConfig.xpLostParticleCount());
            }
            case PlaySoulDebtEffectPayload.ITEMS_AND_XP_LOST -> {
                pulseHud(
                        minecraft,
                        Component.translatable("hud.souldebt.items_and_xp_lost").getString(),
                        SoulDebtConfig.effectColorItemsAndXpLost()
                );
                playSound(
                        minecraft,
                        SoundEvents.BLAZE_HURT,
                        SoulDebtConfig.itemsLostSoundVolume(),
                        SoulDebtConfig.itemsLostSoundPitch()
                );
                spawnParticles(minecraft, ParticleTypes.CRIT, SoulDebtConfig.itemsLostParticleCount());
                spawnParticles(minecraft, ParticleTypes.ENCHANT, SoulDebtConfig.xpLostParticleCount());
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

    private static int clampLives(int lives) {
        return Math.max(0, Math.min(SoulDebtConfig.maxStoredLives(), lives));
    }

    private static int playerHealthStartX(int guiWidth) {
        return guiWidth / 2 - PLAYER_HEALTH_LEFT_OFFSET;
    }

    private static int playerHealthTopY(Minecraft minecraft, int guiHeight) {
        return guiHeight - minecraft.gui.leftHeight;
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0F - value;
        return 1.0F - (inverse * inverse * inverse);
    }

    private static int applyAlpha(int color, float alphaMultiplier) {
        int alpha = (color >>> 24) & 0xFF;
        int adjusted = Math.max(0, Math.min(255, (int) (alpha * alphaMultiplier)));
        return (color & 0x00FFFFFF) | (adjusted << 24);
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
