package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class PipePair {
    // Hitbox ống trên/dưới
    public Rectangle topRect = new Rectangle();
    public Rectangle bottomRect = new Rectangle();

    // Hình học & chuyển động
    public float x;
    public float width;
    public float gap;
    public float speed;

    // Đã cộng điểm cho cặp ống này chưa
    public boolean passed = false;

    // Thông tin thế giới
    private final float worldHeight;
    private final float groundY;

    /** Tạo PipePair tại startX với thông số geometry */
    public PipePair(float startX, float width, float gap, float speed, float worldHeight, float groundY) {
        this.x = startX;
        this.width = width;
        this.gap = gap;
        this.speed = speed;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

        randomsizeHeights();
    }

    /** Cập nhật vị trí (theo delta) */
    public void update(float delta) {
        x -= speed * delta;
        topRect.x = x;
        bottomRect.x = x;
    }

    /** Trả true nếu ống đã ra ngoài trái màn hình */
    public boolean isOffset() { return x + width < 0; }

    /** Tái sử dụng: đặt x mới và random chiều cao */
    public void recycleToRight(float newX) {
        x = newX;
        randomsizeHeights();
        topRect.x = x;
        bottomRect.x = x;
    }

    /** Sinh ngẫu nhiên chiều cao ống (đảm bảo gap hợp lệ) */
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