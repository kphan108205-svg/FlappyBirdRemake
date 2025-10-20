package io.github.some_example_name;

import com.badlogic.gdx.utils.Array;

public class PipeManager {
    // Danh sách cặp ống đang hoạt động
    public final Array<PipePair> pipes = new Array<>();

    // Khoảng cách theo trục X giữa hai cặp ống liên tiếp
    private final float spacingX;

    private boolean paused = false;

    /**
     * Constructor
     * @param count             // Số cặp ống được quản lý đồng thời
     * @param startX            // Tọa độ X của cặp ống đầu tiên 
     * @param pipeWidth         // Bề rộng mỗi ống
     * @param gap               // Khe hỡ giữa ống trên và ống dưới
     * @param speed             // Vận tốc trôi sang trái
     * @param spacingX          // Khoảng cách X giữa các cặp ống
     * @param worldWidth        
     * @param worldHeight       // Chiều cao thế giới
     * @param groundY           // Độ cao mặt đất
     */
    public PipeManager(int count, float startX, float pipeWidth, float gap, float speed, float spacingX, float worldWidth, float worldHeight, float groundY) {
        this.spacingX = spacingX;

        float x = startX;
        for (int i = 0; i < count; i++) {
            PipePair pair = new PipePair(x, pipeWidth, gap, speed, worldHeight, groundY);
            pipes.add(pair);
            x += spacingX;
        }
    }

    public void setPaused(boolean p) { this.paused = p; }

    /** Cập nhật tất cả ống */
    public void update(float delta) {
        if(paused || pipes.size == 0) return;

        // Cập nhật ví trí và tìm x phải nhất trong cùng một lượt
        float rightmostX = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.update(delta);
            if (p.x > rightmostX) rightmostX = p.x;
        }

        // Tái sử dụng các ống đã ra khỏi khung nhìn
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            if(p.isOffset()) {
                p.recycleToRight(rightmostX + spacingX);
                rightmostX = p.x;
            }
        }
    }

    /** Đặt lại toàn bộ dãy ống */
    public void reset(float startX) {
        float x = startX;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.recycleToRight(x);
            x += spacingX;
        }
    }

    public void setGlobalSpeed(float s) {
        for (int i = 0; i < pipes.size; i++)
            pipes.get(i).setSpeed(s);
    }

    public void setGlobalGap(float g) {
        for (int i = 0; i < pipes.size; i++) 
            pipes.get(i).setGap(g);
    }
}
