package io.github.some_example_name;

// ---- LibGDX cơ bản cho một Screen ----
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class PlayScreen implements Screen {
    public static final float V_WIDTH = 980f;
    public static final float V_HEIGHT = 730f;

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;

    // SpriteBatch để vẽ texture
    private SpriteBatch batch;

    // Tài nguyên game và HUD
    private Assets assets;
    private Hud hud;

    // Vị trí và vật lý của bird
    private float birdX = 220f;
    private float birdY = V_HEIGHT * 0.5f;
    private float birdRadius = 18f;

    private float gravity = -1400f;
    private float velocityY = 0f;
    private float jumpImpulse = 380f;

    private float birdAngle = 0f;
    private float birdW = 34f, birdH = 24f;

    private static final float MAX_TILT_UP = 25f; // ngước tối đa
    private static final float MAX_TILT_DOWN = -60f; // cúi tối đa
    private static final float TILT_LERP = 6f; // tốc độ tiến gần

    private static final boolean HARDER_COLLISION = true;
    private Polygon birdPoly;

    private final Circle birdCircle = new Circle(); // hitbox bird
    private float birdAnimTime = 0f; // thời gian cho animation bird
    
    // Chiều cao lớp đất
    private float groundY = 80f;

    // Quản lý các cặp ống
    private PipeManager pipeManager;

    // Điểm số hiện tại
    private int score = 0;

    // Trạng thái game
    private enum State { READY, PLAYING, GAME_OVER }
    private State state = State.READY;
    private float readyBlinkTime = 0f; // hiệu ứng lượn nhẹ khi chờ

    // Constructor 
    public PlayScreen(MainGame game) {
        this.game = game;

        // Khởi tạo camera và viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(V_WIDTH, V_HEIGHT, camera);
        viewport.apply(true);
        camera.position.set(V_WIDTH / 2f, V_HEIGHT / 2f, 0);

        // Khởi tạo batch, assets, HUD
        batch = new SpriteBatch();

        assets = new Assets();
        assets.load();

        if(assets.birdFrames != null && assets.birdFrames.length > 0) {
            TextureRegion fr = assets.birdFrames[0];
            birdW = fr.getRegionWidth();
            birdH = fr.getRegionHeight();
            birdRadius = Math.min(fr.getRegionWidth(), fr.getRegionHeight()) * 0.45f; 
        }

        birdPoly = new Polygon(new float[]{0, 0, birdW, 0, birdW, birdH, 0, birdH});
        birdPoly.setOrigin(birdW/2f, birdH/2f);

        hud = new Hud(assets);

        // Khởi tạo PipeManager (có thể điều chỉnh độ khó)
        pipeManager = new PipeManager(
            4,                     // Số cặp ống
            1100f,                // startX (bên phải màn)
            80f,               // bề rộng ống
            240f,                    // gap (tăng => dễ, giảm => khó)
            240f,                  // speed (giảm => dễ)
            350f,               // spacingX (khoảng cách giữa các cặp) 
            V_WIDTH, V_HEIGHT, groundY
        );
    }

    // Vòng lặp khung hình
    @Override
    public void render(float delta) {
        // Xử lý input người chơi
        handleInput();

        // Cập nhật trạng thái và vật lý
        if(state == State.PLAYING) {
            velocityY += gravity *delta;
            velocityY = MathUtils.clamp(velocityY, -900f, 550f);
            birdY += velocityY * delta;

            float vMin = -900f, vMax = 550f;
            float t = MathUtils.clamp((velocityY - vMin) / (vMax - vMin), 0f, 1f);
            float target = MathUtils.lerp(MAX_TILT_DOWN, MAX_TILT_UP, t);

            float lerpAmt = Math.min(1f, TILT_LERP * delta);
            birdAngle = MathUtils.clamp(MathUtils.lerp(birdAngle, target, lerpAmt),
                    MAX_TILT_DOWN, MAX_TILT_UP);

            // Kiểm tra va chạm với mặt đất
            if(birdY - birdRadius < groundY) {
                birdY = groundY + birdRadius;
                velocityY = 0;
                state = State.GAME_OVER;
                if(assets.sHit != null) assets.sHit.play();
            }

            // Cập nhật hitbox và ống
            birdCircle.set(birdX, birdY, birdRadius);
            pipeManager.update(delta);

            // Tính điểm và kiểm tra va chạm
            scoreWhenPassed();
            checkCollision();
        } else if(state == State.READY) {
            // Bird lượn nhẹ khi chờ
            readyBlinkTime += delta;
            birdY = (V_HEIGHT * 0.55f) + (float)Math.sin(readyBlinkTime * 2f) * 6f;
            birdAngle = MathUtils.lerp(birdAngle, 0f, Math.min(1f, 3f * delta));
            birdCircle.set(birdX, birdY, birdRadius);

            float drawX = birdX - birdW / 2f;
            float drawY = birdY - birdH / 2f;
            if(birdPoly != null) {
                birdPoly.setPosition(drawX, drawY);
                birdPoly.setRotation(birdAngle);
            }
        }

        birdAnimTime += delta;

        // Vẽ toàn bộ khung hình
        Gdx.gl.glClearColor(0.07f, 0.50f, 0.55f, 1f); // màu nền sky
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.enableBlending();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Vẽ nền
        if(assets.bg != null) {
            batch.draw(assets.bg, 0, 0, V_WIDTH, V_HEIGHT);
        }

        if (assets.pipeBodyUp != null && assets.pipeBodyDown != null
                && assets.pipeCapUp != null && assets.pipeCapDown != null) {

            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);

                // Độ dày cap cố định theo bề rộng ống
                float capBase = assets.getCapHeightForWidth(p.width);
                capBase = Math.max(1f, Math.round(capBase));

                // ===== ỐNG DƯỚI (bodyUp + capUp) =====
                float bottomCapH = Math.min(capBase, p.bottomRect.height);
                float bottomBodyH = Math.max(0f, p.bottomRect.height - bottomCapH);

                // body từ đất lên (khớp gradient với capUp)
                if (bottomBodyH > 0f) {
                    batch.draw(assets.pipeBodyUp,
                            p.bottomRect.x, p.bottomRect.y,
                            p.bottomRect.width, bottomBodyH);
                }
                // cap ở ĐỈNH ống dưới
                float bottomCapY = p.bottomRect.y + bottomBodyH;
                batch.draw(assets.pipeCapUp,
                        p.bottomRect.x, bottomCapY,
                        p.bottomRect.width, bottomCapH);

                // ===== ỐNG TRÊN (capDown + bodyDown) =====
                float topCapH = Math.min(capBase, p.topRect.height);
                float topBodyH = Math.max(0f, p.topRect.height - topCapH);

                // cap ở CHÂN ống trên (hướng xuống)
                batch.draw(assets.pipeCapDown,
                        p.topRect.x, p.topRect.y,
                        p.topRect.width, topCapH);

                // body phía trên cap (khớp gradient với capDown)
                if (topBodyH > 0f) {
                    float topBodyY = p.topRect.y + topCapH;
                    batch.draw(assets.pipeBodyDown,
                            p.topRect.x, topBodyY,
                            p.topRect.width, topBodyH);
                }
            }
        }

        // Vẽ bird (animation hoặc fallback hình tròn)
        TextureRegion current = (assets.birdAnim != null)
                ? assets.birdAnim.getKeyFrame(birdAnimTime, true)
                : null;

        if (current != null) {
            float bw = current.getRegionWidth();
            float bh = current.getRegionHeight();

            // Cập nhật kích thước & polygon nếu frame size thay đổi
            if(bw != birdW || bh != birdH) {
                birdW = bw; birdH = bh;
                birdPoly.setVertices(new float[]{0, 0, birdW, 0, birdW, birdH, 0, birdH});
                birdPoly.setOrigin(birdW/2f, birdH/2f);
            }

            // Vẽ xoay quanh tâm
            float drawX = birdX - bw / 2f;
            float drawY = birdY - bh / 2f;
            batch.draw(current, drawX, drawY, bw/2f, bh/2f, bw, bh, 1f, 1f, birdAngle);

            birdPoly.setPosition(drawX, drawY);
            birdPoly.setRotation(birdAngle);
        } else {
            float drawX = birdX - birdW / 2f;
            float drawY = birdY - birdH / 2f;
            if (birdPoly != null) {
                birdPoly.setPosition(drawX, drawY);
                birdPoly.setRotation(birdAngle);
            }
        }

        // Vẽ mặt đất
        if(assets.ground != null) {
            batch.draw(assets.ground, 0, 0, V_WIDTH, groundY);
        }

        // Vẽ HUD và overlay trạng thái
        if (hud != null) {
            if (state == State.PLAYING) {
                hud.renderScoreOutlined(batch); // <<— nền trắng viền đen
            } else {
                hud.render(batch); // READY/GAME_OVER dùng HUD cũ
            }

            if (state == State.READY) {
                hud.renderReady(batch);
            } else if (state == State.GAME_OVER) {
                hud.renderGameOver(batch, score);
            }
        }


        batch.end();
    }

    // Xử lý Input 
    private void handleInput() {
        // Kiểm tra input từ bàn phím hoặc chuột
        boolean pressed = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.justTouched();

        switch (state) {
            case READY:
                if(pressed) {
                    // Bắt đầu chơi: nhảy cú đầu tiên
                    state = State.PLAYING;
                    velocityY = jumpImpulse;
                    birdAngle = MAX_TILT_UP;
                    score = 0;
                    if(hud != null) hud.setScore(0);
                    if(assets.sFlap != null) assets.sFlap.play(); // Âm thanh đập cánh
                }
                break;

            case PLAYING:
                if(pressed) {
                    // Mỗi lần nhấn trong khi đang chơi: bơm vận tốc dương để "đập cánh"
                    velocityY = jumpImpulse;
                    birdAngle = MAX_TILT_UP;
                    if(assets.sFlap != null) assets.sFlap.play();
                }
                break;

            case GAME_OVER:
                if(pressed) {
                    // Nhấn để chơi lại
                    resetGame();
                }
                break;
        }
    }

    // Cộng điểm khi bird vượt qua ống
    private void scoreWhenPassed() {
        for(int i = 0; i < pipeManager.pipes.size; i++) {
            PipePair p = pipeManager.pipes.get(i);
            float triggerX = p.x + p.width; // Mép phải của cặp ống

            if(!p.passed && birdX > triggerX) {
                p.passed = true;
                score++;
                if(assets.sScore != null) assets.sScore.play(); // Âm thanh ghi điểm
                if(hud != null) hud.setScore(score); // Cập nhật HUD
                Gdx.app.log("Score", "score=" + score);
            }
        }
    }

    // Kiểm tra va chạm giữa bird và ống
    private void checkCollision() {
        if (HARDER_COLLISION && birdPoly != null) {
            // Va chạm polygon (chim xoay) với 2 hình chữ nhật của từng ống
            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);

                // polygon cho ống dưới
                float[] rb = new float[] {
                        p.bottomRect.x, p.bottomRect.y,
                        p.bottomRect.x + p.bottomRect.width, p.bottomRect.y,
                        p.bottomRect.x + p.bottomRect.width, p.bottomRect.y + p.bottomRect.height,
                        p.bottomRect.x, p.bottomRect.y + p.bottomRect.height
                };
                Polygon polyBottom = new Polygon(rb);

                // polygon cho ống trên
                float[] rt = new float[] {
                        p.topRect.x, p.topRect.y,
                        p.topRect.x + p.topRect.width, p.topRect.y,
                        p.topRect.x + p.topRect.width, p.topRect.y + p.topRect.height,
                        p.topRect.x, p.topRect.y + p.topRect.height
                };
                Polygon polyTop = new Polygon(rt);

                if (com.badlogic.gdx.math.Intersector.overlapConvexPolygons(birdPoly, polyBottom)
                        || com.badlogic.gdx.math.Intersector.overlapConvexPolygons(birdPoly, polyTop)) {
                    state = State.GAME_OVER;
                    if (assets.sHit != null)
                        assets.sHit.play();
                    return;
                }
            }
        } else {
            // Giữ va chạm cũ bằng hình tròn (dễ hơn)
            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);
                if (Intersector.overlaps(birdCircle, p.topRect) || Intersector.overlaps(birdCircle, p.bottomRect)) {
                    state = State.GAME_OVER;
                    if (assets.sHit != null)
                        assets.sHit.play();
                    return;
                }
            }
        }
    }

    // Reset Game 
    private void resetGame() {
        // Reset trạng thái game về ban đầu
        birdY = V_HEIGHT * 0.5f;
        birdAngle = 0f;
        velocityY = 0f;
        state = State.READY;
        readyBlinkTime = 0f;
        score = 0;
        if(hud != null) {
            hud.reset();
            hud.setScore(0);
        }
        pipeManager.reset(1100f);
    }

    // Bắt buộc có trong Screen
    @Override
    public void resize(int width, int height) {
    // Cập nhật viewport khi thay đổi kích thước cửa sổ
    viewport.update(width, height, true);
    }

    @Override public void show() {} // Gọi khi setScreen(this)
    @Override public void hide() {} // Gọi khi chuyển sang screen khác
    @Override public void pause() {} // Mobile: app tạm dừng
    @Override public void resume() {} // Mobile: app quay lại

    @Override 
    public void dispose() {
    // Giải phóng tài nguyên
    if(batch != null) batch.dispose();
    if(assets != null) assets.dispose();
    }
}