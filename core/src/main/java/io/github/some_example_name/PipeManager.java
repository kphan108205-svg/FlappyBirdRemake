package io.github.some_example_name;

import com.badlogic.gdx.utils.Array;

public class PipeManager {
    public final Array<PipePair> pipes = new Array<>();

    private final float spacingX;

    private boolean paused = false;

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

    public void update(float delta) {
        if(paused || pipes.size == 0) return;
        float rightmostX = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            p.update(delta);
            if (p.x > rightmostX) rightmostX = p.x;
        }

        for (int i = 0; i < pipes.size; i++) {
            PipePair p = pipes.get(i);
            if(p.isOffset()) {
                p.recycleToRight(rightmostX + spacingX);
                rightmostX = p.x;
            }
        }
    }
}
