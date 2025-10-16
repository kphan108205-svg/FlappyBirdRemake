package io.github.some_example_name;

import com.badlogic.gdx.utils.Array;

public class PipeManager {
    // Danh sách cặp ống đang hoạt động
    public final Array<PipePair> pipes = new Array<>();

    // Cấu hình
    private final float spacingX;
    private final float worldWidth;
    private final float worldHeight;
    private final float groundY;

    // Khởi tạo PipeManager
    public PipeManager(int count, float startX, float pipeWidth, float gap, float speed, float spacingX, float worldWidth, float worldHeight, float groundY) {
        this.spacingX = spacingX;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.groundY = groundY;

        // Tạo N cặp ống
        float x = startX;
        for (int i = 0; i < count; i++) {
            PipePair pair = new PipePair(x, pipeWidth, gap, speed, worldHeight, groundY);
            pipes.add(pair);
            x += spacingX;
        }
    }

    // Cập nhật ống mỗi frame
    public void update(float delta) {
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.update(delta);

            // Tái sử dụng khi đã ra khỏi màn hình trái
            if (p.isOffset()) {
                float rightmostX = findRightmostX();
                p.recycleToRight(rightmostX + spacingX);
            }
        }
    }

    // Tìm X bên phải nhất của các ống
    private float findRightmostX() {
        float max = -Float.MAX_VALUE;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            if (p.x > max) max = p.x;
        }
        return max;
    }

    // Reset vị trí ống bắt đầu từ startX
    public void reset(float startX) {
        float x = startX;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.recycleToRight(x);
            x += spacingX;
        }
    }
}
