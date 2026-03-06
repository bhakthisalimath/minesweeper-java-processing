package minesweeper;

import processing.core.PImage;

public class Mine {
    private int mineAnimationCount = 0;
    private boolean exploding;

    public Mine() {}

    public void explode() {
        this.exploding = true;
    }

    public boolean isExploding() {
        return exploding;
    }

    public boolean incrementMineAnimation() {
        if (this.mineAnimationCount >= 9) return true;
        this.mineAnimationCount += 1;
        return false;
    }

    public void tick() {
        if (exploding) {
            incrementMineAnimation();
        }
    }

    public PImage getSprite(App app) {
        return app.getSprite("mine"+mineAnimationCount);
    }
}
