package net.mirai.souldebt.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.mirai.souldebt.SoulDebt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class SoulDebtConfig {
    public static final int MAX_STORED_LIVES = 10;

    private static final int DEFAULT_ITEMS_REMOVED_PER_DEATH = 1;
    private static final int LIVES_CONSUMED_PER_DEATH = 1;
    private static final boolean DEFAULT_REMOVE_WHOLE_STACK = true;
    private static final boolean DEFAULT_ENABLE_XP_LOSS_ON_ITEM_PENALTY = true;
    private static final int DEFAULT_XP_LOSS_PERCENT_ON_ITEM_PENALTY = 25;
    private static final boolean DEFAULT_BLOCK_PLAYER_XP_ORB_DROP_ON_DEATH = true;
    private static final boolean DEFAULT_AFFECT_CREATIVE_PLAYERS = false;
    private static final boolean DEFAULT_AFFECT_SPECTATOR_PLAYERS = false;
    private static final boolean DEFAULT_ENABLE_CLIENT_CHAT_MESSAGES = true;
    private static final boolean DEFAULT_SHOW_HUD = true;
    private static final int DEFAULT_HUD_OFFSET_X = 0;
    private static final int DEFAULT_HUD_OFFSET_Y = 0;
    private static final int DEFAULT_HUD_FLOATING_TEXT_OFFSET_X = 2;
    private static final int DEFAULT_HUD_FLOATING_TEXT_OFFSET_Y = -12;
    private static final int DEFAULT_HUD_FLOATING_TEXT_RISE_PIXELS = 14;
    private static final boolean DEFAULT_ENABLE_LIFE_APPLE_OFFER = true;
    private static final int DEFAULT_LIFE_APPLE_EMERALD_COST = 32;
    private static final int DEFAULT_LIFE_APPLE_LIVES_GRANTED = 1;
    private static final int DEFAULT_LIFE_APPLE_MAX_USES = 3;
    private static final int DEFAULT_LIFE_APPLE_XP_REWARD = 2;
    private static final double DEFAULT_LIFE_APPLE_PRICE_MULTIPLIER = 0.05D;
    private static final boolean DEFAULT_LIFE_APPLE_MOB_DROPS_ENABLED = true;
    private static final double DEFAULT_COMMON_DROP_CHANCE_PERCENT = 1.0D;
    private static final double DEFAULT_MEDIUM_DROP_CHANCE_PERCENT = 5.0D;
    private static final double DEFAULT_STRONG_DROP_CHANCE_PERCENT = 10.0D;
    private static final double DEFAULT_ELITE_DROP_CHANCE_PERCENT = 20.0D;
    private static final double DEFAULT_BOSS_DROP_CHANCE_PERCENT = 100.0D;
    private static final int DEFAULT_COMMON_DROP_AMOUNT = 1;
    private static final int DEFAULT_MEDIUM_DROP_AMOUNT = 1;
    private static final int DEFAULT_STRONG_DROP_AMOUNT = 2;
    private static final int DEFAULT_ELITE_DROP_AMOUNT = 2;
    private static final int DEFAULT_BOSS_DROP_AMOUNT = 5;
    private static final boolean DEFAULT_EFFECTS_ENABLED = true;
    private static final boolean DEFAULT_PLAY_EFFECT_SOUNDS = true;
    private static final boolean DEFAULT_PLAY_EFFECT_PARTICLES = true;
    private static final boolean DEFAULT_SHOW_HUD_PULSE_ON_EFFECTS = true;
    private static final boolean DEFAULT_SHOW_HUD_FLOATING_TEXT = true;
    private static final long DEFAULT_EFFECT_PULSE_DURATION_MS = 1200L;
    private static final int DEFAULT_EFFECT_COLOR_DEFAULT = 0xFF55FFFF;
    private static final int DEFAULT_EFFECT_COLOR_PURCHASE_SUCCESS = 0xFF55FF55;
    private static final int DEFAULT_EFFECT_COLOR_PURCHASE_FAILED = 0xFFFF5555;
    private static final int DEFAULT_EFFECT_COLOR_LIFE_CONSUMED = 0xFF55FFFF;
    private static final int DEFAULT_EFFECT_COLOR_ITEMS_LOST = 0xFFFFAA00;
    private static final int DEFAULT_EFFECT_COLOR_XP_LOST = 0xFFFF5555;
    private static final int DEFAULT_EFFECT_COLOR_ITEMS_AND_XP_LOST = 0xFFFFAA00;
    private static final double DEFAULT_PURCHASE_SUCCESS_SOUND_VOLUME = 0.8D;
    private static final double DEFAULT_PURCHASE_SUCCESS_SOUND_PITCH = 1.2D;
    private static final double DEFAULT_PURCHASE_FAILED_SOUND_VOLUME = 0.7D;
    private static final double DEFAULT_PURCHASE_FAILED_SOUND_PITCH = 1.0D;
    private static final double DEFAULT_LIFE_CONSUMED_SOUND_VOLUME = 0.7D;
    private static final double DEFAULT_LIFE_CONSUMED_SOUND_PITCH = 1.1D;
    private static final double DEFAULT_ITEMS_LOST_SOUND_VOLUME = 0.5D;
    private static final double DEFAULT_ITEMS_LOST_SOUND_PITCH = 0.8D;
    private static final double DEFAULT_XP_LOST_SOUND_VOLUME = 0.6D;
    private static final double DEFAULT_XP_LOST_SOUND_PITCH = 0.7D;
    private static final int DEFAULT_PURCHASE_SUCCESS_PARTICLE_COUNT = 6;
    private static final int DEFAULT_PURCHASE_FAILED_PARTICLE_COUNT = 5;
    private static final int DEFAULT_LIFE_CONSUMED_PARTICLE_COUNT = 8;
    private static final int DEFAULT_ITEMS_LOST_PARTICLE_COUNT = 8;
    private static final int DEFAULT_XP_LOST_PARTICLE_COUNT = 10;

    public static final Server SERVER;
    public static final ModConfigSpec SPEC;

    private static volatile Set<ResourceLocation> protectedItemsCache = parseProtectedItems(Server.defaultProtectedItems());
    private static volatile boolean configLoaded;

    static {
        Pair<Server, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(Server::new);
        SERVER = pair.getLeft();
        SPEC = pair.getRight();
    }

    private SoulDebtConfig() {
    }

    public static void onConfigEvent(ModConfig config) {
        if (config.getSpec() == SPEC) {
            configLoaded = true;
            rebuildCache();
            formatLoadedConfig(config);
        }
    }

    public static boolean isItemProtected(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return protectedItemsCache.contains(key);
    }

    public static int getItemsRemovedPerDeath() {
        return configLoaded ? SERVER.itemsRemovedPerDeath.get() : DEFAULT_ITEMS_REMOVED_PER_DEATH;
    }

    public static int maxStoredLives() {
        return MAX_STORED_LIVES;
    }

    public static int lifeCostPerDeath() {
        return LIVES_CONSUMED_PER_DEATH;
    }

    public static boolean removeWholeStack() {
        return configLoaded ? SERVER.removeWholeStack.get() : DEFAULT_REMOVE_WHOLE_STACK;
    }

    public static boolean enableXpLossOnItemPenalty() {
        return configLoaded ? SERVER.enableXpLossOnItemPenalty.get() : DEFAULT_ENABLE_XP_LOSS_ON_ITEM_PENALTY;
    }

    public static int xpLossPercentOnItemPenalty() {
        return configLoaded ? SERVER.xpLossPercentOnItemPenalty.get() : DEFAULT_XP_LOSS_PERCENT_ON_ITEM_PENALTY;
    }

    public static boolean blockPlayerXpOrbDropOnDeath() {
        return configLoaded
                ? SERVER.blockPlayerXpOrbDropOnDeath.get()
                : DEFAULT_BLOCK_PLAYER_XP_ORB_DROP_ON_DEATH;
    }

    public static boolean allowCreativePunishment() {
        return configLoaded ? SERVER.affectCreativePlayers.get() : DEFAULT_AFFECT_CREATIVE_PLAYERS;
    }

    public static boolean allowSpectatorPunishment() {
        return configLoaded ? SERVER.affectSpectatorPlayers.get() : DEFAULT_AFFECT_SPECTATOR_PLAYERS;
    }

    public static boolean clientChatMessagesEnabled() {
        return configLoaded ? SERVER.enableClientChatMessages.get() : DEFAULT_ENABLE_CLIENT_CHAT_MESSAGES;
    }

    public static boolean showHud() {
        return DEFAULT_SHOW_HUD;
    }

    public static int hudOffsetX() {
        return DEFAULT_HUD_OFFSET_X;
    }

    public static int hudOffsetY() {
        return DEFAULT_HUD_OFFSET_Y;
    }

    public static int hudFloatingTextOffsetX() {
        return DEFAULT_HUD_FLOATING_TEXT_OFFSET_X;
    }

    public static int hudFloatingTextOffsetY() {
        return DEFAULT_HUD_FLOATING_TEXT_OFFSET_Y;
    }

    public static int hudFloatingTextRisePixels() {
        return DEFAULT_HUD_FLOATING_TEXT_RISE_PIXELS;
    }

    public static boolean enableLifeAppleOffer() {
        return configLoaded ? SERVER.enableLifeAppleOffer.get() : DEFAULT_ENABLE_LIFE_APPLE_OFFER;
    }

    public static int lifeAppleEmeraldCost() {
        return configLoaded ? SERVER.lifeAppleEmeraldCost.get() : DEFAULT_LIFE_APPLE_EMERALD_COST;
    }

    public static int lifeAppleLivesGranted() {
        return configLoaded ? SERVER.lifeAppleLivesGranted.get() : DEFAULT_LIFE_APPLE_LIVES_GRANTED;
    }

    public static int lifeAppleMaxUses() {
        return configLoaded ? SERVER.lifeAppleMaxUses.get() : DEFAULT_LIFE_APPLE_MAX_USES;
    }

    public static int lifeAppleXpReward() {
        return configLoaded ? SERVER.lifeAppleXpReward.get() : DEFAULT_LIFE_APPLE_XP_REWARD;
    }

    public static float lifeApplePriceMultiplier() {
        return configLoaded
                ? SERVER.lifeApplePriceMultiplier.get().floatValue()
                : (float) DEFAULT_LIFE_APPLE_PRICE_MULTIPLIER;
    }

    public static boolean lifeAppleMobDropsEnabled() {
        return configLoaded ? SERVER.lifeAppleMobDropsEnabled.get() : DEFAULT_LIFE_APPLE_MOB_DROPS_ENABLED;
    }

    public static LifeAppleMobDropRule getLifeAppleMobDropRule(ResourceLocation entityId) {
        if (matchesMob(entityId, commonMobDrops())) {
            return new LifeAppleMobDropRule(commonDropChancePercent(), commonDropAmount());
        }
        if (matchesMob(entityId, mediumMobDrops())) {
            return new LifeAppleMobDropRule(mediumDropChancePercent(), mediumDropAmount());
        }
        if (matchesMob(entityId, strongMobDrops())) {
            return new LifeAppleMobDropRule(strongDropChancePercent(), strongDropAmount());
        }
        if (matchesMob(entityId, eliteMobDrops())) {
            return new LifeAppleMobDropRule(eliteDropChancePercent(), eliteDropAmount());
        }
        if (matchesMob(entityId, bossMobDrops())) {
            return new LifeAppleMobDropRule(bossDropChancePercent(), bossDropAmount());
        }
        return null;
    }

    public static boolean effectsEnabled() {
        return DEFAULT_EFFECTS_ENABLED;
    }

    public static boolean playEffectSounds() {
        return DEFAULT_PLAY_EFFECT_SOUNDS;
    }

    public static boolean playEffectParticles() {
        return DEFAULT_PLAY_EFFECT_PARTICLES;
    }

    public static boolean showHudPulseOnEffects() {
        return DEFAULT_SHOW_HUD_PULSE_ON_EFFECTS;
    }

    public static boolean showHudFloatingText() {
        return DEFAULT_SHOW_HUD_FLOATING_TEXT;
    }

    public static long effectPulseDurationMs() {
        return DEFAULT_EFFECT_PULSE_DURATION_MS;
    }

    public static int effectColorDefault() {
        return DEFAULT_EFFECT_COLOR_DEFAULT;
    }

    public static int effectColorPurchaseSuccess() {
        return DEFAULT_EFFECT_COLOR_PURCHASE_SUCCESS;
    }

    public static int effectColorPurchaseFailed() {
        return DEFAULT_EFFECT_COLOR_PURCHASE_FAILED;
    }

    public static int effectColorLifeConsumed() {
        return DEFAULT_EFFECT_COLOR_LIFE_CONSUMED;
    }

    public static int effectColorItemsLost() {
        return DEFAULT_EFFECT_COLOR_ITEMS_LOST;
    }

    public static int effectColorXpLost() {
        return DEFAULT_EFFECT_COLOR_XP_LOST;
    }

    public static int effectColorItemsAndXpLost() {
        return DEFAULT_EFFECT_COLOR_ITEMS_AND_XP_LOST;
    }

    public static float purchaseSuccessSoundVolume() {
        return (float) DEFAULT_PURCHASE_SUCCESS_SOUND_VOLUME;
    }

    public static float purchaseSuccessSoundPitch() {
        return (float) DEFAULT_PURCHASE_SUCCESS_SOUND_PITCH;
    }

    public static float purchaseFailedSoundVolume() {
        return (float) DEFAULT_PURCHASE_FAILED_SOUND_VOLUME;
    }

    public static float purchaseFailedSoundPitch() {
        return (float) DEFAULT_PURCHASE_FAILED_SOUND_PITCH;
    }

    public static float lifeConsumedSoundVolume() {
        return (float) DEFAULT_LIFE_CONSUMED_SOUND_VOLUME;
    }

    public static float lifeConsumedSoundPitch() {
        return (float) DEFAULT_LIFE_CONSUMED_SOUND_PITCH;
    }

    public static float itemsLostSoundVolume() {
        return (float) DEFAULT_ITEMS_LOST_SOUND_VOLUME;
    }

    public static float itemsLostSoundPitch() {
        return (float) DEFAULT_ITEMS_LOST_SOUND_PITCH;
    }

    public static float xpLostSoundVolume() {
        return (float) DEFAULT_XP_LOST_SOUND_VOLUME;
    }

    public static float xpLostSoundPitch() {
        return (float) DEFAULT_XP_LOST_SOUND_PITCH;
    }

    public static int purchaseSuccessParticleCount() {
        return DEFAULT_PURCHASE_SUCCESS_PARTICLE_COUNT;
    }

    public static int purchaseFailedParticleCount() {
        return DEFAULT_PURCHASE_FAILED_PARTICLE_COUNT;
    }

    public static int lifeConsumedParticleCount() {
        return DEFAULT_LIFE_CONSUMED_PARTICLE_COUNT;
    }

    public static int itemsLostParticleCount() {
        return DEFAULT_ITEMS_LOST_PARTICLE_COUNT;
    }

    public static int xpLostParticleCount() {
        return DEFAULT_XP_LOST_PARTICLE_COUNT;
    }

    private static double commonDropChancePercent() {
        return configLoaded ? SERVER.commonDropChancePercent.get() : DEFAULT_COMMON_DROP_CHANCE_PERCENT;
    }

    private static double mediumDropChancePercent() {
        return configLoaded ? SERVER.mediumDropChancePercent.get() : DEFAULT_MEDIUM_DROP_CHANCE_PERCENT;
    }

    private static double strongDropChancePercent() {
        return configLoaded ? SERVER.strongDropChancePercent.get() : DEFAULT_STRONG_DROP_CHANCE_PERCENT;
    }

    private static double eliteDropChancePercent() {
        return configLoaded ? SERVER.eliteDropChancePercent.get() : DEFAULT_ELITE_DROP_CHANCE_PERCENT;
    }

    private static double bossDropChancePercent() {
        return configLoaded ? SERVER.bossDropChancePercent.get() : DEFAULT_BOSS_DROP_CHANCE_PERCENT;
    }

    private static int commonDropAmount() {
        return configLoaded ? SERVER.commonDropAmount.get() : DEFAULT_COMMON_DROP_AMOUNT;
    }

    private static int mediumDropAmount() {
        return configLoaded ? SERVER.mediumDropAmount.get() : DEFAULT_MEDIUM_DROP_AMOUNT;
    }

    private static int strongDropAmount() {
        return configLoaded ? SERVER.strongDropAmount.get() : DEFAULT_STRONG_DROP_AMOUNT;
    }

    private static int eliteDropAmount() {
        return configLoaded ? SERVER.eliteDropAmount.get() : DEFAULT_ELITE_DROP_AMOUNT;
    }

    private static int bossDropAmount() {
        return configLoaded ? SERVER.bossDropAmount.get() : DEFAULT_BOSS_DROP_AMOUNT;
    }

    private static List<? extends String> commonMobDrops() {
        return configLoaded ? SERVER.commonMobDrops.get() : Server.defaultCommonMobDrops();
    }

    private static List<? extends String> mediumMobDrops() {
        return configLoaded ? SERVER.mediumMobDrops.get() : Server.defaultMediumMobDrops();
    }

    private static List<? extends String> strongMobDrops() {
        return configLoaded ? SERVER.strongMobDrops.get() : Server.defaultStrongMobDrops();
    }

    private static List<? extends String> eliteMobDrops() {
        return configLoaded ? SERVER.eliteMobDrops.get() : Server.defaultEliteMobDrops();
    }

    private static List<? extends String> bossMobDrops() {
        return configLoaded ? SERVER.bossMobDrops.get() : Server.defaultBossMobDrops();
    }

    private static boolean matchesMob(ResourceLocation entityId, List<? extends String> mobIds) {
        for (String mobId : mobIds) {
            ResourceLocation location = ResourceLocation.tryParse(mobId);
            if (entityId.equals(location)) {
                return true;
            }
        }
        return false;
    }

    private static void rebuildCache() {
        Set<ResourceLocation> parsed = parseProtectedItems(Server.defaultProtectedItems());
        if (configLoaded) {
            try {
                parsed.addAll(parseProtectedItems(SERVER.protectedItems.get()));
            } catch (IllegalStateException ex) {
                SoulDebt.LOGGER.warn("Soul Debt config not ready yet; keeping protected items defaults.");
            }
        }

        protectedItemsCache = parsed;
        SoulDebt.LOGGER.info("Soul Debt loaded {} protected item ids (configLoaded={}).", parsed.size(), configLoaded);
    }

    private static void formatLoadedConfig(ModConfig config) {
        if (config.getLoadedConfig() == null) {
            return;
        }

        Path path;
        try {
            path = config.getFullPath();
        } catch (IllegalStateException ex) {
            return;
        }

        CommentedConfig loaded = config.getLoadedConfig().config();
        loaded.remove("lives");

        TomlWriter writer = new TomlWriter();
        writer.setIndentArrayElementsPredicate(SoulDebtConfig::shouldWriteArrayVertically);

        StringWriter stringWriter = new StringWriter();
        writer.write(loaded, stringWriter);
        String formatted = stringWriter.toString();

        try {
            if (Files.exists(path) && formatted.equals(Files.readString(path, StandardCharsets.UTF_8))) {
                return;
            }
            writer.write(loaded, path, WritingMode.REPLACE_ATOMIC);
        } catch (Exception ex) {
            SoulDebt.LOGGER.warn("Unable to format Soul Debt config at {}.", path, ex);
        }
    }

    private static boolean shouldWriteArrayVertically(List<?> values) {
        if (values.size() <= 1) {
            return false;
        }

        for (Object value : values) {
            if (!(value instanceof String)) {
                return false;
            }
        }

        return true;
    }

    private static Set<ResourceLocation> parseProtectedItems(List<? extends String> ids) {
        Set<ResourceLocation> parsed = new HashSet<>();
        for (String id : ids) {
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location != null) {
                parsed.add(location);
            }
        }
        return parsed;
    }

    private static boolean validateStringList(Object value) {
        if (!(value instanceof List<?> list)) {
            return false;
        }

        for (Object entry : list) {
            if (!(entry instanceof String id) || ResourceLocation.tryParse(id) == null) {
                return false;
            }
        }

        return true;
    }

    private static boolean validateVanillaEntityList(Object value) {
        if (!(value instanceof List<?> list)) {
            return false;
        }

        for (Object entry : list) {
            if (!(entry instanceof String id)) {
                return false;
            }

            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null || !"minecraft".equals(location.getNamespace())) {
                return false;
            }
        }

        return true;
    }

    public record LifeAppleMobDropRule(double chancePercent, int amount) {
    }

    public static final class Server {
        public final ModConfigSpec.IntValue itemsRemovedPerDeath;
        public final ModConfigSpec.BooleanValue removeWholeStack;
        public final ModConfigSpec.BooleanValue enableXpLossOnItemPenalty;
        public final ModConfigSpec.IntValue xpLossPercentOnItemPenalty;
        public final ModConfigSpec.BooleanValue blockPlayerXpOrbDropOnDeath;
        public final ModConfigSpec.BooleanValue affectCreativePlayers;
        public final ModConfigSpec.BooleanValue affectSpectatorPlayers;
        public final ModConfigSpec.BooleanValue enableClientChatMessages;
        public final ModConfigSpec.BooleanValue enableLifeAppleOffer;
        public final ModConfigSpec.IntValue lifeAppleEmeraldCost;
        public final ModConfigSpec.IntValue lifeAppleLivesGranted;
        public final ModConfigSpec.IntValue lifeAppleMaxUses;
        public final ModConfigSpec.IntValue lifeAppleXpReward;
        public final ModConfigSpec.DoubleValue lifeApplePriceMultiplier;
        public final ModConfigSpec.BooleanValue lifeAppleMobDropsEnabled;
        public final ModConfigSpec.ConfigValue<List<? extends String>> commonMobDrops;
        public final ModConfigSpec.DoubleValue commonDropChancePercent;
        public final ModConfigSpec.IntValue commonDropAmount;
        public final ModConfigSpec.ConfigValue<List<? extends String>> mediumMobDrops;
        public final ModConfigSpec.DoubleValue mediumDropChancePercent;
        public final ModConfigSpec.IntValue mediumDropAmount;
        public final ModConfigSpec.ConfigValue<List<? extends String>> strongMobDrops;
        public final ModConfigSpec.DoubleValue strongDropChancePercent;
        public final ModConfigSpec.IntValue strongDropAmount;
        public final ModConfigSpec.ConfigValue<List<? extends String>> eliteMobDrops;
        public final ModConfigSpec.DoubleValue eliteDropChancePercent;
        public final ModConfigSpec.IntValue eliteDropAmount;
        public final ModConfigSpec.ConfigValue<List<? extends String>> bossMobDrops;
        public final ModConfigSpec.DoubleValue bossDropChancePercent;
        public final ModConfigSpec.IntValue bossDropAmount;
        public final ModConfigSpec.ConfigValue<List<? extends String>> protectedItems;

        private Server(ModConfigSpec.Builder builder) {
            builder.push("death");
            itemsRemovedPerDeath = builder
                    .comment("How many random slots are deleted when the player has no lives left.")
                    .translation("souldebt.config.items_removed_per_death")
                    .defineInRange("items_removed_per_death", DEFAULT_ITEMS_REMOVED_PER_DEATH, 1, 40);
            removeWholeStack = builder
                    .comment("If true, the entire slot stack is deleted. If false, only one item is removed.")
                    .translation("souldebt.config.remove_whole_stack")
                    .define("remove_whole_stack", DEFAULT_REMOVE_WHOLE_STACK);
            enableXpLossOnItemPenalty = builder
                    .comment("If true, players can also lose XP when they die without stored lives.")
                    .translation("souldebt.config.enable_xp_loss_on_item_penalty")
                    .define("enable_xp_loss_on_item_penalty", DEFAULT_ENABLE_XP_LOSS_ON_ITEM_PENALTY);
            xpLossPercentOnItemPenalty = builder
                    .comment("Percent of total XP points removed when player dies without lives.")
                    .translation("souldebt.config.xp_loss_percent_on_item_penalty")
                    .defineInRange("xp_loss_percent_on_item_penalty", DEFAULT_XP_LOSS_PERCENT_ON_ITEM_PENALTY, 0, 100);
            blockPlayerXpOrbDropOnDeath = builder
                    .comment("If true, player death never drops XP orbs.")
                    .translation("souldebt.config.block_player_xp_orb_drop_on_death")
                    .define("block_player_xp_orb_drop_on_death", DEFAULT_BLOCK_PLAYER_XP_ORB_DROP_ON_DEATH);
            affectCreativePlayers = builder
                    .comment("If true, creative players are still punished by Soul Debt.")
                    .translation("souldebt.config.affect_creative_players")
                    .define("affect_creative_players", DEFAULT_AFFECT_CREATIVE_PLAYERS);
            affectSpectatorPlayers = builder
                    .comment("If true, spectator players are still punished by Soul Debt.")
                    .translation("souldebt.config.affect_spectator_players")
                    .define("affect_spectator_players", DEFAULT_AFFECT_SPECTATOR_PLAYERS);
            builder.pop();

            builder.push("messages");
            enableClientChatMessages = builder
                    .comment("If false, Soul Debt does not send chat messages to players.")
                    .translation("souldebt.config.enable_client_chat_messages")
                    .define("enable_client_chat_messages", DEFAULT_ENABLE_CLIENT_CHAT_MESSAGES);
            builder.pop();

            builder.push("trader_offer");
            enableLifeAppleOffer = builder
                    .comment("If true, Wandering Trader gains a native offer that sells a Soul Debt life apple.")
                    .translation("souldebt.config.enable_life_apple_offer")
                    .define("enable_life_apple_offer", DEFAULT_ENABLE_LIFE_APPLE_OFFER);
            lifeAppleEmeraldCost = builder
                    .comment("Emerald cost for the Soul Debt life apple offer.")
                    .translation("souldebt.config.life_apple_emerald_cost")
                    .defineInRange("life_apple_emerald_cost", DEFAULT_LIFE_APPLE_EMERALD_COST, 1, 64);
            lifeAppleLivesGranted = builder
                    .comment("Lives granted when consuming a marked Soul Debt life apple.")
                    .translation("souldebt.config.life_apple_lives_granted")
                    .defineInRange("life_apple_lives_granted", DEFAULT_LIFE_APPLE_LIVES_GRANTED, 1, 100);
            lifeAppleMaxUses = builder
                    .comment("How many times each trader can sell the Soul Debt life apple offer.")
                    .translation("souldebt.config.life_apple_max_uses")
                    .defineInRange("life_apple_max_uses", DEFAULT_LIFE_APPLE_MAX_USES, 1, 64);
            lifeAppleXpReward = builder
                    .comment("Trader XP gained when the Soul Debt life apple is purchased.")
                    .translation("souldebt.config.life_apple_xp_reward")
                    .defineInRange("life_apple_xp_reward", DEFAULT_LIFE_APPLE_XP_REWARD, 0, 20);
            lifeApplePriceMultiplier = builder
                    .comment("Price multiplier used by the Soul Debt life apple offer.")
                    .translation("souldebt.config.life_apple_price_multiplier")
                    .defineInRange("life_apple_price_multiplier", DEFAULT_LIFE_APPLE_PRICE_MULTIPLIER, 0.0D, 5.0D);
            builder.pop();

            builder.push("life_apple_mob_drops");
            lifeAppleMobDropsEnabled = builder
                    .comment("If true, vanilla mobs killed by players can drop marked Soul Debt life apples.")
                    .translation("souldebt.config.life_apple_mob_drops_enabled")
                    .define("enabled", DEFAULT_LIFE_APPLE_MOB_DROPS_ENABLED);
            commonMobDrops = defineMobList(builder, "common_mobs", defaultCommonMobDrops());
            commonDropChancePercent = defineChance(builder, "common_chance_percent", DEFAULT_COMMON_DROP_CHANCE_PERCENT);
            commonDropAmount = defineAmount(builder, "common_amount", DEFAULT_COMMON_DROP_AMOUNT);
            mediumMobDrops = defineMobList(builder, "medium_mobs", defaultMediumMobDrops());
            mediumDropChancePercent = defineChance(builder, "medium_chance_percent", DEFAULT_MEDIUM_DROP_CHANCE_PERCENT);
            mediumDropAmount = defineAmount(builder, "medium_amount", DEFAULT_MEDIUM_DROP_AMOUNT);
            strongMobDrops = defineMobList(builder, "strong_mobs", defaultStrongMobDrops());
            strongDropChancePercent = defineChance(builder, "strong_chance_percent", DEFAULT_STRONG_DROP_CHANCE_PERCENT);
            strongDropAmount = defineAmount(builder, "strong_amount", DEFAULT_STRONG_DROP_AMOUNT);
            eliteMobDrops = defineMobList(builder, "elite_mobs", defaultEliteMobDrops());
            eliteDropChancePercent = defineChance(builder, "elite_chance_percent", DEFAULT_ELITE_DROP_CHANCE_PERCENT);
            eliteDropAmount = defineAmount(builder, "elite_amount", DEFAULT_ELITE_DROP_AMOUNT);
            bossMobDrops = defineMobList(builder, "boss_mobs", defaultBossMobDrops());
            bossDropChancePercent = defineChance(builder, "boss_chance_percent", DEFAULT_BOSS_DROP_CHANCE_PERCENT);
            bossDropAmount = defineAmount(builder, "boss_amount", DEFAULT_BOSS_DROP_AMOUNT);
            builder.pop();

            builder.push("protected_items");
            protectedItems = builder
                    .comment("Items in this list are never deleted by Soul Debt.")
                    .translation("souldebt.config.protected_items")
                    .define("ids", new ArrayList<>(defaultProtectedItems()), SoulDebtConfig::validateStringList);
            builder.pop();
        }

        private static ModConfigSpec.ConfigValue<List<? extends String>> defineMobList(
                ModConfigSpec.Builder builder,
                String key,
                List<String> defaults
        ) {
            return builder
                    .comment("Vanilla entity ids that belong to this Soul Apple drop tier.")
                    .translation("souldebt.config." + key)
                    .define(key, new ArrayList<>(defaults), SoulDebtConfig::validateVanillaEntityList);
        }

        private static ModConfigSpec.DoubleValue defineChance(
                ModConfigSpec.Builder builder,
                String key,
                double defaultValue
        ) {
            return builder
                    .comment("Percent chance for this tier to drop Soul Apples when killed by a player.")
                    .translation("souldebt.config." + key)
                    .defineInRange(key, defaultValue, 0.0D, 100.0D);
        }

        private static ModConfigSpec.IntValue defineAmount(
                ModConfigSpec.Builder builder,
                String key,
                int defaultValue
        ) {
            return builder
                    .comment("Soul Apple stack size dropped when this tier succeeds.")
                    .translation("souldebt.config." + key)
                    .defineInRange(key, defaultValue, 0, 64);
        }

        private static List<String> defaultCommonMobDrops() {
            return List.of(
                    "minecraft:zombie",
                    "minecraft:husk",
                    "minecraft:drowned",
                    "minecraft:spider",
                    "minecraft:phantom",
                    "minecraft:skeleton",
                    "minecraft:pillager",
                    "minecraft:creeper",
                    "minecraft:slime",
                    "minecraft:silverfish"
            );
        }

        private static List<String> defaultMediumMobDrops() {
            return List.of(
                    "minecraft:witch",
                    "minecraft:shulker",
                    "minecraft:ghast",
                    "minecraft:cave_spider",
                    "minecraft:stray",
                    "minecraft:bogged"
            );
        }

        private static List<String> defaultStrongMobDrops() {
            return List.of(
                    "minecraft:enderman",
                    "minecraft:blaze",
                    "minecraft:vex",
                    "minecraft:wither_skeleton",
                    "minecraft:piglin",
                    "minecraft:breeze"
            );
        }

        private static List<String> defaultEliteMobDrops() {
            return List.of(
                    "minecraft:ravager",
                    "minecraft:vindicator",
                    "minecraft:guardian",
                    "minecraft:evoker",
                    "minecraft:hoglin"
            );
        }

        private static List<String> defaultBossMobDrops() {
            return List.of(
                    "minecraft:elder_guardian",
                    "minecraft:ender_dragon",
                    "minecraft:wither",
                    "minecraft:warden",
                    "minecraft:piglin_brute"
            );
        }

        private static List<String> defaultProtectedItems() {
            return List.of(
                    "minecraft:netherite_ingot",
                    "minecraft:netherite_scrap",
                    "minecraft:ancient_debris",
                    "minecraft:netherite_block",
                    "minecraft:netherite_sword",
                    "minecraft:netherite_pickaxe",
                    "minecraft:netherite_axe",
                    "minecraft:netherite_shovel",
                    "minecraft:netherite_hoe",
                    "minecraft:netherite_helmet",
                    "minecraft:netherite_chestplate",
                    "minecraft:netherite_leggings",
                    "minecraft:netherite_boots",
                    "minecraft:netherite_upgrade_smithing_template",
                    "minecraft:elytra",
                    "minecraft:mace",
                    "minecraft:heavy_core",
                    "minecraft:nether_star",
                    "minecraft:dragon_egg",
                    "minecraft:dragon_head",
                    "minecraft:beacon",
                    "minecraft:end_crystal",
                    "minecraft:enchanted_golden_apple",
                    "minecraft:totem_of_undying",
                    "minecraft:shulker_box",
                    "minecraft:white_shulker_box",
                    "minecraft:orange_shulker_box",
                    "minecraft:magenta_shulker_box",
                    "minecraft:light_blue_shulker_box",
                    "minecraft:yellow_shulker_box",
                    "minecraft:lime_shulker_box",
                    "minecraft:pink_shulker_box",
                    "minecraft:gray_shulker_box",
                    "minecraft:light_gray_shulker_box",
                    "minecraft:cyan_shulker_box",
                    "minecraft:purple_shulker_box",
                    "minecraft:blue_shulker_box",
                    "minecraft:brown_shulker_box",
                    "minecraft:green_shulker_box",
                    "minecraft:red_shulker_box",
                    "minecraft:black_shulker_box",
                    "minecraft:recovery_compass",
                    "minecraft:echo_shard",
                    "minecraft:heart_of_the_sea",
                    "minecraft:ominous_trial_key",
                    "minecraft:trial_key",
                    "sophisticatedbackpacks:backpack",
                    "sophisticatedbackpacks:copper_backpack",
                    "sophisticatedbackpacks:iron_backpack",
                    "sophisticatedbackpacks:gold_backpack",
                    "sophisticatedbackpacks:diamond_backpack",
                    "sophisticatedbackpacks:netherite_backpack",
                    "travelersbackpack:standard",
                    "travelersbackpack:bat",
                    "travelersbackpack:bee",
                    "travelersbackpack:blaze",
                    "travelersbackpack:bookshelf",
                    "travelersbackpack:cactus",
                    "travelersbackpack:cake",
                    "travelersbackpack:chicken",
                    "travelersbackpack:coal",
                    "travelersbackpack:cow",
                    "travelersbackpack:creeper",
                    "travelersbackpack:diamond",
                    "travelersbackpack:dragon",
                    "travelersbackpack:emerald",
                    "travelersbackpack:end",
                    "travelersbackpack:enderman",
                    "travelersbackpack:fox",
                    "travelersbackpack:ghast",
                    "travelersbackpack:gold",
                    "travelersbackpack:hay",
                    "travelersbackpack:horse",
                    "travelersbackpack:iron",
                    "travelersbackpack:iron_golem",
                    "travelersbackpack:lapis",
                    "travelersbackpack:magma_cube",
                    "travelersbackpack:melon",
                    "travelersbackpack:nether",
                    "travelersbackpack:netherite",
                    "travelersbackpack:ocelot",
                    "travelersbackpack:pig",
                    "travelersbackpack:pumpkin",
                    "travelersbackpack:quartz",
                    "travelersbackpack:redstone",
                    "travelersbackpack:sandstone",
                    "travelersbackpack:sheep",
                    "travelersbackpack:skeleton",
                    "travelersbackpack:snow",
                    "travelersbackpack:spider",
                    "travelersbackpack:sponge",
                    "travelersbackpack:squid",
                    "travelersbackpack:villager",
                    "travelersbackpack:warden",
                    "travelersbackpack:wither",
                    "travelersbackpack:wolf"
            );
        }
    }
}
