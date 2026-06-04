package net.mirai.souldebt.data;

public final class SoulDebtLives implements ISoulDebtLives {
    private int lives;

    @Override
    public int getLives() {
        return lives;
    }

    @Override
    public void setLives(int lives) {
        this.lives = Math.max(0, lives);
    }
}
