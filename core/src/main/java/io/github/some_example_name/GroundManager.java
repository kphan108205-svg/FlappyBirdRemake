package io.github.some_example_name;

public class GroundManager {
    private float x1, x2;
    private final float width, height;
    private boolean scrolling = true;

    public GroundManager(float viewportWidth, float groundY) {
        this.width = viewportWidth;
        this.height = groundY;
        this.x1 = 0f;
        this.x2 = viewportWidth;
    }

    public void update(float speed, float delta) {
        if (!scrolling) return;
        x1 -= speed * delta;
        x2 -= speed * delta;
        if (x1 + width <= 0f) x1 = x2 + width;
        if (x2 + width <= 0f) x2 = x1 + width;
    }

    public float getX1() { return x1; }
    public float getX2() { return x2; }
    public float getY() { return height; }

    public void setScrolling(boolean s) { this.scrolling = s; }
    public boolean isScrolling() { return scrolling; }

    public void resetPositions() { x1 = 0f; x2 = width; }
}
