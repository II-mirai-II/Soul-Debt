package net.mirai.souldebt.util;

import net.mirai.souldebt.SoulDebt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SoulDebtLifeApple {
    private static final String LIFE_APPLE_TAG = SoulDebt.MOD_ID + ":life_apple";

    private SoulDebtLifeApple() {
    }

    public static ItemStack create() {
        return create(1);
    }

    public static ItemStack create(int count) {
        ItemStack result = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, Math.max(1, count));
        result.getOrCreateTag().putBoolean(LIFE_APPLE_TAG, true);
        result.setHoverName(Component.translatable("item.souldebt.life_apple_name"));
        return result;
    }

    public static boolean isMarked(ItemStack stack) {
        if (!stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return false;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return false;
        }

        return tag.getBoolean(LIFE_APPLE_TAG);
    }
}
