package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class PipePair {
    // Hitbox của 2 ống trên và dưới
    public Rectangle topRect = new Rectangle();
    public Rectangle bottomRect = new Rectangle();

    // Hình học và chuyển động: vị trí x, bề rộng, khoảng cách giữa hai ống, tốc độ
    public float x;
    public float width;
    public float gap;
    public float speed;

    // Cờ cộng điểm (đánh dấu đã cộng điểm cho cặp ống này hay chưa)
    public boolean passed = false;
    
    // Ngữ cảnh thế giới: chiều cao khung và chiều cao mặt đất
    private final float worldHeight;
    private final float groundY;

    /** Constructor */
    public PipePair(float startX, float width, float gap, float speed, float worldHeight, float groundY) {
        this.x = startX;
        this.width = width;
        this.gap = gap;
        this.speed = speed;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

        randomizeHeights();
    }

    /** Cập nhật vị trí theo delta time */
    public void update(float delta) {
        x -= speed * delta;
        topRect.x = x;
        bottomRect.x = x;
    }

    /** @return true nếu toàn bộ cặp ống đã trôi qua mép trái màn hình */
    public boolean isOffset() {
        return x + width < 0;
    }

    /** Đưa ống sang phải (tái sử dụng), random lại độ cao */
    public void recycleToRight(float newX) {
        x = newX;
        randomizeHeights();
        topRect.x = x;
        bottomRect.x = x;
    }

    /** Random chiều cao hai ống (top/bottom) sao cho vẫn có khoảng trống hợp lệ */
    public void randomizeHeights() {
        // Tâm khe hở phải cách mặt đất và trần một khoảng an toàn
        float minMid = groundY + gap * 0.6f;
        float maxMid = worldHeight - gap * 0.6f;
        float midY = MathUtils.random(minMid, maxMid);

        // Tính chiều cao ống dưới & ống trên
        float bottomHeight = midY - gap / 2f - groundY;
        float topHeight = worldHeight - (midY + gap / 2f);

        // Đảm bảo mỗi ống có độ dày tối thiểu
        bottomHeight = Math.max(bottomHeight, 20f);
        topHeight = Math.max(topHeight, 20f);

        // Cập nhật hitbox cho 2 ống
        bottomRect.set(x, groundY, width, bottomHeight);
        topRect.set(x, groundY + bottomHeight + gap, width, topHeight);

        passed = false;
    }

    public void setSpeed(float s) { this.speed = s; }
    public void setGap(float g) {
        this.gap = g;
    }
}