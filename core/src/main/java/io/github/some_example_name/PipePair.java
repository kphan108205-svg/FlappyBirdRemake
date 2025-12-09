package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class PipePair {
    public Rectangle topRect = new Rectangle();
    public Rectangle bottomRect = new Rectangle();

    public float x;
    public float width;
    public float gap;
    public float speed;

    public boolean passed = false;

    private final float worldHeight;
    private final float groundY;

    public PipePair(float startX, float width, float gap, float speed, float worldHeight, float groundY) {
        this.x = startX;
        this.width = width;
        this.gap = gap;
        this.speed = speed;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

        randomsizeHeights();
    }

    public void update(float delta) {
        x -= speed * delta;
        topRect.x = x;
        bottomRect.x = x;
    }

    public boolean isOffset() { return x + width < 0; }

    public void recycleToRight(float newX) {
        x = newX;
        randomsizeHeights();
        topRect.x = x;
        bottomRect.x = x;
    }

    public void randomsizeHeights() {
        float minMid = groundY + gap * 0.6f;
        float maxMid = worldHeight - gap * 0.6f;
        float midY = MathUtils.random(minMid, maxMid);

        float bottomHeight = midY - gap / 2f - groundY;
        float topHeight = worldHeight - (midY + gap / 2f);

        bottomHeight = Math.max(bottomHeight, 20f);
        topHeight = Math.max(topHeight, 20f);

        bottomRect.set(x, groundY, width, bottomHeight);
        topRect.set(x, groundY + bottomHeight + gap, width, topHeight);

        passed = false;
    }

    public void setSpeed(float s) { this.speed = s; }
    public void setGap(float g) { this.gap = g; }
}