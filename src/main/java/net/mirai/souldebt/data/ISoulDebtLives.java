package net.mirai.souldebt.data;

import net.minecraftforge.common.capabilities.AutoRegisterCapability;

@AutoRegisterCapability
public interface ISoulDebtLives {
    int getLives();

    void setLives(int lives);
}
