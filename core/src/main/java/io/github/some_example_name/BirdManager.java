package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;

public class BirdManager {
    public float x, y;
    public float width, height;
    public float radius;
    public float velocityY = 0f;
    public float birdAngle = 0f;

    private final float jumpImpulse = 380f;     // Lực đẩy khi chim bay
    private final float MIN_V = -900f, MAX_V = 550f; // Giới hạn vận tốc chim
    private final float MAX_TILT_UP = 25f;      // Góc nghiêng tối đa khi chim bay lên
    private final float MAX_TILT_DOWN = -60f;   // Góc nghiêng tối đa khi chim rơi xuống
    private final float TILT_LERP = 6f;         // Tốc độ điều chỉnh góc nghiêng chim khi di chuyển (càng lớn càng nhanh)

    public float animTime = 0f;

    public final Circle hitCircle = new Circle();
    public final Polygon hitPoly;

    private final Assets assets;

    public BirdManager(Assets assets, float startX, float startY, float w, float h) {
        this.assets = assets;
        this.x = startX;
        this.y = startY;
        this.width = w;
        this.height = h;
        this.radius = Math.min(width, height) * 0.45f;
        hitPoly = new Polygon(new float[]{0,0,width,0,width,height,0,height});
        hitPoly.setOrigin(width/2f, height/2f);
    }

    public void update(float delta, float gravity) {
        velocityY += gravity * delta;
        velocityY = MathUtils.clamp(velocityY, MIN_V, MAX_V);
        y += velocityY * delta;

        float t = MathUtils.clamp((velocityY - MIN_V) / (MAX_V - MIN_V), 0f, 1f);
        float target = MathUtils.lerp(MAX_TILT_DOWN, MAX_TILT_UP, t);
        birdAngle = MathUtils.clamp(MathUtils.lerp(birdAngle, target, Math.min(1f, TILT_LERP * delta)), MAX_TILT_DOWN, MAX_TILT_UP);

        hitCircle.set(x, y, radius);
        float drawX = x - width/2f;
        float drawY = y - height/2f;
        hitPoly.setPosition(drawX, drawY);
        hitPoly.setRotation(birdAngle);
    }

    public void jump() {
        this.velocityY = jumpImpulse;
        this.birdAngle = MAX_TILT_UP;
        if (assets.sFlap != null) assets.sFlap.play();
    }

    public void draw(SpriteBatch batch) {
        TextureRegion current = (assets.birdAnim != null) ? assets.birdAnim.getKeyFrame(animTime, true) : null;
        if (current != null) {
            float bw = current.getRegionWidth();
            float bh = current.getRegionHeight();
            if (bw != width || bh != height) {
                width = bw; height = bh;
                hitPoly.setVertices(new float[]{0,0,width,0,width,height,0,height});
                hitPoly.setOrigin(width/2f, height/2f);
            }
            float drawX = x - bw/2f;
            float drawY = y - bh/2f;
            batch.draw(current, drawX, drawY, bw/2f, bh/2f, bw, bh, 1f, 1f, birdAngle);
            hitPoly.setPosition(drawX, drawY);
            hitPoly.setRotation(birdAngle);
        } else {
            float drawX = x - width/2f;
            float drawY = y - height/2f;
            hitPoly.setPosition(drawX, drawY);
            hitPoly.setRotation(birdAngle);
        }
    }

    public float bottomY() { return y - height/2f; }
    public float topY() { return y + height/2f; }
}
