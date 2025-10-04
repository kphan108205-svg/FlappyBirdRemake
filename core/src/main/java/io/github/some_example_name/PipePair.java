package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class PipePair {
    // Hitbox của 2 ống
    public Rectangle topRect = new Rectangle(); // Ống trên
    public Rectangle bottomRect = new Rectangle(); // Ống dưới

    // Thông số hình học và chuyển động
    public float x;      // Hoành độ chung của cặp ống
    public float width;  // Bề rộng ống
    public float gap;    // Khoảng trống giữa 2 ống
    public float speed;  // Tốc độ di chuyển sang trái

    // Cờ cộng điểm cho mỗi cặp ống
    public boolean passed = false;
    
    // Bối cảnh khung ảo
    private final float worldHeight;
    private final float groundY;

    /**
     * @param startX                vị trí x ban đầu của cặp ống (thường là bên phải màn hình)
     * @param width                 bề rộng mỗi ống
     * @param gap                   khoảng trống giữa 2 ống (độ khó)
     * @param speed                 tốc độ chạy sang trái
     * @param worldHeight           chiều cao khung ảo (V_HEIGHT)
     * @param groundY               độ cao mặt đất (để ống dưới không đè mặt đất)
     */

    public PipePair(float startX, float width, float gap, float speed, float worldHeight, float groundY) {
        this.x = startX;
        this.width = width;
        this.gap = gap;
        this.speed = speed;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

    // Khởi tạo vị trí lỗ hổng và chiều cao 2 ống
    randomizeHeights();
    }

    /**
     * Tạo lại "vị trí lỗ hổng" theo trục Y một cách ngẫu nhiên, rồi cập nhật topRect/bottomRect.
     * Ý tưởng:
     * - Chọn tọa độ Y của tâm lỗ hỏng (midY) trong vùng an toàn [groundY + gap*0.6, worldHeight - gap*0.6].
     * - Từ midY và gap, suy ra chiều cao ống dưới & trên.
     */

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

    /**
     * Cập nhật vị trí theo thời gian (delta giấy).
     * - Giảm x theo speed -> ống chạy sang trái.
     * - Đồng bộ lại x của 2 hitbox
     */

    public void update(float delta) {
    x -= speed * delta;
    topRect.x = x;
    bottomRect.x = x;
    }

    /**
     * Đã ra khỏi màn hình trái chưa?
     * true nếu cạnh phải của ống (x + width) < 0
     */

    public boolean isOffset() {
    return x + width < 0;
    }

    /**
     * Đưa cặp ống này ra một x mới bên phải và random lại độ cao.
     * Dùng khi tái sử dụng để tiết kiệm cấp phát.`
     */

    public void recycleToRight(float newX) {
    x = newX;
    randomizeHeights();
    topRect.x = x;
    bottomRect.x = x;
    }
}