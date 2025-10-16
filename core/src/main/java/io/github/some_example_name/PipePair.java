package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class PipePair {
    // Hitbox của 2 ống (top = ống trên, bottom = ống dưới)
    public Rectangle topRect = new Rectangle();
    public Rectangle bottomRect = new Rectangle();

    // Hình học và chuyển động: vị trí x, bề rộng, gap, tốc độ
    public float x;
    public float width;
    public float gap;
    public float speed;

    // Cờ cộng điểm (true nếu đã cộng điểm cho cặp ống này)
    public boolean passed = false;
    
    // Ngữ cảnh thế giới: chiều cao khung và chiều cao mặt đất
    private final float worldHeight;
    private final float groundY;

    public PipePair(float startX, float width, float gap, float speed, float worldHeight, float groundY) {
        this.x = startX;
        this.width = width;
        this.gap = gap;
        this.speed = speed;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

        // Khởi tạo vị trí lỗ hổng và kích thước 2 ống
        randomizeHeights();
    }

    public void randomizeHeights() {
        // Tâm lỗ hổng phải cách mặt đất và trần một khoảng an toàn
        float minMid = groundY + gap * 0.6f;
        float maxMid = worldHeight - gap * 0.6f;
        float midY = MathUtils.random(minMid, maxMid); // Chọn ngẫu nhiên trong khoảng an toàn

        // Tính chiều cao ống dưới và ống trên
        float bottomHeight = midY - gap / 2f - groundY; // Phần từ mặt đất lên đến lỗ hổng
        float topHeight = worldHeight - (midY + gap / 2f); // phần từ lỗ hổng lên trần

        // Đảm bảo mỗi ống có độ dày tối thiểu
        bottomHeight = Math.max(bottomHeight, 20f);
        topHeight = Math.max(topHeight, 20f);

        // Cập nhật hitbox cho 2 ống
        bottomRect.set(x, groundY, width, bottomHeight);
        topRect.set(x, groundY + bottomHeight + gap, width, topHeight);

        // Reset cờ điểm cho cặp ống mới
        passed = false;
    }

    // Cập nhật vị trí theo delta (dịch sang trái theo speed)
    public void update(float delta) {
        x -= speed * delta;
        topRect.x = x;
        bottomRect.x = x;
    }

    // Trả về true nếu cặp ống đã ra khỏi mép trái (cạnh phải < 0)
    public boolean isOffset() {
        return x + width < 0;
    }

    // Tái sử dụng: đặt lại x và random lại chiều cao
    public void recycleToRight(float newX) {
        x = newX;
        randomizeHeights();
        topRect.x = x;
        bottomRect.x = x;
    }
}