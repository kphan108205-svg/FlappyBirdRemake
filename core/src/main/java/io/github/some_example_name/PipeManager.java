package io.github.some_example_name;

import com.badlogic.gdx.utils.Array;

public class PipeManager {
    // Danh sách các ống đang hoạt động
    public final Array<PipePair> pipes = new Array<>();

    // Tham số cấu hình
    private final float spacingX; // Khoảng cách theo trục X giữa các cặp ống
    private final float worldWidth; // Chiều rộng khung ảo
    private final float worldHeight; // Chiều cao khung ảo
    private final float groundY; // Độ cao mặt đất

    /**
     * @param count         số cặp ống hiển thị đồng thời
     * @param startX        tọa độ X của cặp ống đầu tiên (nằm ngoài mép phải màn hình để trối vào)
     * @param pipeWidth     bề rộng mỗi ống
     * @param gap           khoảng trống giữa 2 ống (độ khó)
     * @param speed         tốc độ di chuyển sang trái (px ảo/ giấy)
     * @param spacingX      khoảng cách X giữa 2 cặp ống liên tiếp
     * @param worldWidth    chiều rộng khung ảo
     * @param worldHeight   chiều cao khung ảo
     * @param groundY       chiều cao mặt đất
     */

    public PipeManager(int count, float startX, float pipeWidth, float gap, float speed, float spacingX, float worldWidth, float worldHeight, float groundY) {
        this.spacingX = spacingX;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

        // Tạo N cặp ống, xếp lần lượt từ phải sang xa hơn bên phải
        float x = startX;
        for (int i = 0; i < count; i++) {
            PipePair pair = new PipePair(x, pipeWidth, gap, speed, worldHeight, groundY);
            pipes.add(pair);
            x += spacingX; // Mỗi cặp cách nhau spacingX
        }
    }

    /** Cập nhật toàn bộ ống mỗi frame */
    public void update(float delta) {
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.update(delta);

            // Nếu cặp ống này đã đi hết sang trái (cạnh phải < 0) => tái sử dụng
            if (p.isOffset()) {
                float rightmostX = findRightmostX();
                // Đưa cặp ống này ra phía bên phải ống hiện đang xa nhất + khoảng cách spacingX
                p.recycleToRight(rightmostX + spacingX);
            }
        }
    }

    /** Tìm X lớn nhất hiện tại (ống xa bên phải nhất) */
    private float findRightmostX() {
        float max = -Float.MAX_VALUE;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            if (p.x > max) max = p.x;
        }
        return max;
    }

    /**
     * Reset toàn bộ hệ thống về trạng thái ban đầu (dùng khi restart game).
     * - startX: tọa độ X mới cho cặp ống đầu tiên.
     * - Các cặp tiếp theo cách nhau spacingX.
     */

    public void reset(float startX) {
        float x = startX;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.recycleToRight(x); // Đồng thời random lại chiều cao reset cờ passed
            x += spacingX;
        }
    }
}
