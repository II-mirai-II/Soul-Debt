package net.mirai.souldebt.data;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public final class SoulDebtLivesProvider implements ICapabilitySerializable<CompoundTag> {
    private static final String LIVES_KEY = "lives";

    private final SoulDebtLives lives = new SoulDebtLives();
    private final LazyOptional<ISoulDebtLives> optional = LazyOptional.of(() -> lives);

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction side) {
        return SoulDebtAttachments.LIVES_CAPABILITY.orEmpty(capability, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(LIVES_KEY, lives.getLives());
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        lives.setLives(tag.getInt(LIVES_KEY));
    }

    public void invalidate() {
        optional.invalidate();
    }
}
