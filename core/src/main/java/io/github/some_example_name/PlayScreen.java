package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class PlayScreen implements Screen {
    // Kích thước
    public static final float V_WIDTH = 980f;
    public static final float V_HEIGHT = 730f;

    @SuppressWarnings("unused")
    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;

    // Rendering & assets
    private SpriteBatch batch;
    private Assets assets;
    private Hud hud;

    // Bird physics
    private float birdX = 220f;
    private float birdY = V_HEIGHT * 0.5f;
    private float birdRadius = 18f;

    private float velocityY = 0f;
    private final float gravity = -1400f;
    private final float jumpImpulse = 380f;

    private float birdAngle = 0f;
    private float birdW = 34f, birdH = 24f;

    private static final float MAX_TILT_UP = 25f;       // Góc ngước tối đa
    private static final float MAX_TILT_DOWN = -60f;    // Góc cúi tối đa
    private static final float TILT_LERP = 6f;          // Tốc độ làm mượt góc

    private static final boolean HARDER_COLLISION = true;

    private final Circle birdCircle = new Circle();                     // Hitbox tròn
    private final Polygon birdPoly;                                     // Hitbox polygon theo góc xoay
    private final Polygon tmpPolyBottom = new Polygon(new float[8]);    // Polygon tạm cho ống dưới
    private final Polygon tmpPolyTop = new Polygon(new float[8]);       // Polygon tạm cho ống trên

    private float birdAnimTime = 0f; // 

    // Background
    private Texture currentBg;
    private Texture nextBg;

    private boolean bgTileable = true;
    private float bgParallaxRatio = 0.25f;

    private float bgX1 = 0f, bgX2 = V_WIDTH;

    private boolean fading = false;
    private float fadeT = 0f;
    private float fadeDuration = 1.5f;

    private final int FADE_STEP = 15;
    private int nextFadeScore = FADE_STEP;

    private final float FALLBACK_PIPE_SPEED = 240f;
    
    // Pipes & Ground
    private final float groundY = 80f; // Chiều cao mặt đất
    private float groundX1 = 0f;
    private float groundX2 = V_WIDTH;
    private final PipeManager pipeManager;

    // Title UI
    private float btnX, btnY, btnW, btnH; // Vị trí và kích thước nút Play
    private final Vector2 touchWorld = new Vector2();

    // Score & State
    private int score = 0;

    private enum State { TITLE, READY, PLAYING, GAME_OVER }
    private State state = State.READY;
    private float readyBlinkTime = 0f;

    // Difficulty
    private enum DiffPhase{ P0, P1, P2, P3, P4 }
    private enum Challenge{ NONE, WIND, SMALL_GAP, QUICK, DARK }

    private DiffPhase phase = DiffPhase.P0;
    private Challenge challenge = Challenge.NONE;

    private float challengeTimer = 0f;
    private float challengeDuration = 8f; // thời lượng mỗi challenge (s)
    private float challengeCooldown = 12f; // cooldown giữa các challenge (s)
    private float cooldownTimer = 0f;

    private float windT = 0f;               // bộ đếm gió
    private float challengeSpeedBonus = 0f; // cộng tốc độ tạm thời
    private float challengeGapPenalty = 0f; // trừ khe ống tạm thời
    private float gravityOscAmp = 0f;       // biên độ dao động trọng lực
    private int nextChallengeAt = 15;       // mốc điểm kích hoạt challenge

    // Baseline (điểm -> speed/gap)
    private float baselineSpeed = 240f;
    private float baselineGap = 240f;

    // Giới hạn an toàn
    private static final float MIN_GAP = 150f;
    private static final float MAX_SPEED = 420f;

    /** Constructor */
    public PlayScreen(MainGame game) {
        this.game = game;

        // Camera + Viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(V_WIDTH, V_HEIGHT, camera);
        viewport.apply(true);
        camera.position.set(V_WIDTH / 2f, V_HEIGHT / 2f, 0);

        // Renderer & Assets
        batch = new SpriteBatch();
        assets = new Assets();
        assets.load();

        // HUD
        hud = new Hud(assets); 

        // Chọn nền ban đầu (random 1 trong 2 nếu có đầy đủ)
        if (assets.bgDay != null && assets.bgNight != null) {
            if (MathUtils.randomBoolean()) {
                currentBg = assets.bgDay;
                nextBg = assets.bgNight;
            } else {
                currentBg = assets.bgNight;
                nextBg = assets.bgDay;
            }
        } else {
            currentBg = assets.bgDay != null ? assets.bgDay : assets.bgNight;
            nextBg = currentBg;
        }

        // Reset scroll & fade & mốc điểm
        bgX1 = 0f;
        bgX2 = V_WIDTH;
        fading = false;
        fadeT = 0f;
        nextFadeScore = FADE_STEP; // bắt đầu chờ mốc 15

        // Chim: lấy kích thước từ frame đầu tiên nếu có animation
        if (assets.birdFrames != null && assets.birdFrames.length > 0) {
            TextureRegion fr = assets.birdFrames[0];
            birdW = fr.getRegionWidth();
            birdH = fr.getRegionHeight();
            birdRadius = Math.min(birdW, birdH) * 0.45f; 
        }

        // Ground
        groundX1 = 0f;
        groundX2 = V_WIDTH;

        // Polygon "hộp xoay" cho chim
        birdPoly = new Polygon(new float[]{0, 0, birdW, 0, birdW, birdH, 0, birdH});
        birdPoly.setOrigin(birdW / 2f, birdH / 2f);

        // Ống
        pipeManager = new PipeManager(
            4,                  // Số cặp ống
            1100f,              // startX
            80f,                // bề rộng ống
            240f,               // gap
            240f,               // speed
            450f,               // spacingX
            V_WIDTH, V_HEIGHT, groundY
        );
        pipeManager.setPaused(true); // đứng yên từ đầu

        // Title setup
        state = State.TITLE;

        birdX = V_WIDTH * 0.5f;
        birdY = V_HEIGHT * 0.50f;

        if (assets.btnPlay != null) {
            btnW = assets.btnPlay.getWidth();
            btnH = assets.btnPlay.getHeight();
            float targetW = V_WIDTH * 0.22f;
            float s = Math.min(1f, targetW / btnW);
            btnW *= s; btnH *= s;
            btnX = (V_WIDTH - btnW) * 0.5f;
            btnY = groundY + 60f;
        }
    }

    /** Render loop */
    @Override
    public void render(float delta) {
        handleInput();

        // Cập nhật vật lý và trạng thái
        if (state == State.PLAYING) {
            // Độ khó (baseline + challenge)
            int scoreNowForDiff = getCurrentScore();
            DiffPhase newPhase = phaseForScore(scoreNowForDiff);
            if (newPhase != phase) {
                phase = newPhase;
                applyBaselineForPhase(phase);
            }
            maybeStartChallenge(scoreNowForDiff);
            updateChallenge(delta);
            syncPipeParams();

            // Vật lý rơi/nhảy
            float gNow = gravity;
            if (challenge == Challenge.WIND && gravityOscAmp > 0f) {
                gNow += MathUtils.sin(windT * 2.2f) * gravityOscAmp;
            }
            velocityY += gNow * delta;
            velocityY = MathUtils.clamp(velocityY, -900f, 550f);
            birdY += velocityY * delta;

            // Hướng chim theo vận tốc
            float vMin = -900f, vMax = 550f;
            float t = MathUtils.clamp((velocityY - vMin) / (vMax - vMin), 0f, 1f);
            float target = MathUtils.lerp(MAX_TILT_DOWN, MAX_TILT_UP, t);
            birdAngle = MathUtils.clamp(
                MathUtils.lerp(birdAngle, target, Math.min(1f, TILT_LERP * delta)),
                MAX_TILT_DOWN, MAX_TILT_UP
            );

            // Chạm đất => GAME_OVER
            if (birdY - birdRadius < groundY) {
                birdY = groundY + birdRadius;
                velocityY = 0;
                enterState(State.GAME_OVER);
                if (assets.sHit != null) assets.sHit.play();
            }

            // Chạm trần viewport => ép vào trần
            if (birdY + birdRadius > V_HEIGHT) {
                birdY = V_HEIGHT - birdRadius;
                if (velocityY > 0) velocityY = 0f;
            }

            // Cập nhật hitbox
            birdCircle.set(birdX, birdY, birdRadius);

            // Cập nhật polygon NGAY BÂY GIỜ (trước collision)
            float drawX = birdX - birdW / 2f;
            float drawY = birdY - birdH / 2f;
            birdPoly.setPosition(drawX, drawY);
            birdPoly.setRotation(birdAngle);

            // Cập nhật ống
            pipeManager.update(delta);

            // Background fade theo điểm
            int scoreNow = getCurrentScore();
            if (!fading && scoreNow >= nextFadeScore) {
                fading = true;
                fadeT = 0f;
                nextFadeScore += FADE_STEP;
            }
            if (fading) {
                fadeT += delta / fadeDuration;
                if (fadeT >= 1f) {
                    fadeT = 1f;
                    Texture tmp = currentBg;
                    currentBg = nextBg;
                    nextBg = tmp;
                    fading = false;
                }
            }

            // BG parallax
            if (bgTileable) {
                float parallaxSpeed = getPipeSpeed() * bgParallaxRatio;
                bgX1 -= parallaxSpeed * delta;
                bgX2 -= parallaxSpeed * delta;
                final float w = V_WIDTH;
                if (bgX1 + w <= 0f) bgX1 = bgX2 + w;
                if (bgX2 + w <= 0f) bgX2 = bgX1 + w;
            }

            // Ground scroll
            float s = getPipeSpeed();
            groundX1 -= s * delta;
            groundX2 -= s * delta;
            final float w = V_WIDTH;
            if (groundX1 + w <= 0f) groundX1 = groundX2 + w;
            if (groundX2 + w <= 0f) groundX2 = groundX1 + w;

            // Điểm và va chạm
            scoreWhenPassed();
            checkCollision();

        } else if (state == State.READY) {
            // Chim lượn nhẹ lúc chờ
            readyBlinkTime += delta;
            birdY = (V_HEIGHT * 0.55f) + (float)Math.sin(readyBlinkTime * 2f) * 6f;
            birdAngle = MathUtils.lerp(birdAngle, 0f, Math.min(1f, 3f * delta));

            // Cập nhật polygon theo vị trí hiện tại
            float drawX = birdX - birdW / 2f;
            float drawY = birdY - birdH / 2f;
            birdPoly.setPosition(drawX, drawY);
            birdPoly.setRotation(birdAngle);
            birdCircle.set(birdX, birdY, birdRadius);

        } else if (state == State.TITLE) {
            readyBlinkTime += delta;
            birdY = (V_HEIGHT * 0.50f) + (float) Math.sin(readyBlinkTime * 2f) * 6f;
            birdAngle = MathUtils.lerp(birdAngle, 0f, Math.min(1f, 3f * delta));
        }

        birdAnimTime += delta;

        // Draw
        Gdx.gl.glClearColor(0.07f, 0.50f, 0.55f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.enableBlending();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Background
        batch.setColor(1, 1, 1, 1);
        if (currentBg != null) {
            if (bgTileable) {
                batch.draw(currentBg, bgX1, 0f, V_WIDTH, V_HEIGHT);
                batch.draw(currentBg, bgX2, 0f,  V_WIDTH, V_HEIGHT);
            } else {
                batch.draw(currentBg, 0f, 0f, V_WIDTH, V_HEIGHT);
            }
        }
        if (fading && nextBg != null) {
            batch.setColor(1, 1, 1, fadeT);
            if (bgTileable) {
                batch.draw(nextBg, bgX1, 0f, V_WIDTH, V_HEIGHT);
                batch.draw(nextBg, bgX2, 0f, V_WIDTH, V_HEIGHT);
            } else {
                batch.draw(nextBg, 0f, 0f, V_WIDTH, V_HEIGHT);
            }
            batch.setColor(1, 1, 1, 1);
        }

        // Title
        if (state == State.TITLE) {
            // Mặt đất
            if (assets.ground != null)
                batch.draw(assets.ground, 0, 0, V_WIDTH, groundY);

            // Logo
            if (assets.titleLogo != null) {
                float maxW = V_WIDTH * 0.70f;
                float w = assets.titleLogo.getWidth();
                float h = assets.titleLogo.getHeight();
                float s = Math.min(1f, maxW / w);
                w *= s; h *= s;
                float x = (V_WIDTH - w) * 0.5f;
                float y = V_HEIGHT * 0.70f - h * 0.5f;
                batch.draw(assets.titleLogo, x, y, w, h);
            }

            // Chim lượn nhẹ
            TextureRegion current = (assets.birdAnim != null)
                    ? assets.birdAnim.getKeyFrame(birdAnimTime, true)
                    : null;
            if (current != null) {
                float bw = current.getRegionWidth(), bh = current.getRegionHeight();
                float drawX = birdX - bw / 2f, drawY = birdY - bh / 2f;
                batch.draw(current, drawX, drawY, bw / 2f, bh / 2f, bw, bh, 1f, 1f, birdAngle);
            }

            // Nút Play
            if (assets.btnPlay != null)
                batch.draw(assets.btnPlay, btnX, btnY, btnW, btnH);

            batch.end();
            return;
        }

        // Ground
        if (assets.ground != null) {
            if (state == State.PLAYING || state == State.GAME_OVER) {
                batch.draw(assets.ground, groundX1, 0f, V_WIDTH, groundY);
                batch.draw(assets.ground, groundX2, 0f, V_WIDTH, groundY);
            } else {
                batch.draw(assets.ground, 0f, 0f, V_WIDTH, groundY);
            }
        }

        // Pipes
        drawPipes();

        // Bird
        drawBird();

        // HUD
        if (hud != null) {
            hud.renderScoreOutlined(batch); // Thống nhất style ở mọi state
            if (state == State.READY) {
                hud.renderReady(batch);
            } else if (state == State.GAME_OVER) {
                hud.renderGameOver(batch, score);
            }
        }

        // DARK overlay khi đang chơi (nếu muốn áp dụng ở PLAYING)
        if (state == State.PLAYING && challenge == Challenge.DARK && assets.white1x1 != null) {
            batch.setColor(0f, 0f, 0f, 0.95f);
            batch.draw(assets.white1x1, 0f, 0f, V_WIDTH, V_HEIGHT);
            batch.setColor(1f, 1f, 1f, 1f);
        }

        batch.end();
    }

    /** Xử lý input */
    private void handleInput() {
        boolean pressed = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.justTouched();

        switch (state) {
            case TITLE:
                if (pressed) {
                    touchWorld.set(Gdx.input.getX(), Gdx.input.getY());
                    viewport.unproject(touchWorld);

                    if ((assets.btnPlay == null) ||(touchWorld.x >= btnX && touchWorld.x <= btnX + btnW && touchWorld.y >= btnY && touchWorld.y <= btnY + btnH)) {

                        // Sang READY
                        birdX = 220f;
                        birdY = V_HEIGHT * 0.5f;
                        velocityY = 0f;
                        birdAngle = 0f;

                        resetDifficultyAndChallenge();

                        pipeManager.reset(1100f);
                        pipeManager.setPaused(true);
                        
                        enterState(State.READY);
                        if (assets.sFlap != null) assets.sFlap.play();
                    }
                }
                break;

            case READY:
                if (pressed) {
                    // Bắt đầu chơi
                    velocityY = jumpImpulse;
                    birdAngle = MAX_TILT_UP;
                    score = 0;
                    if (hud != null) hud.setScore(0);
                    if (assets.sFlap != null) assets.sFlap.play();

                    pipeManager.setPaused(false);
                    enterState(State.PLAYING);
                }
                break;

            case PLAYING:
                if (pressed) {
                    velocityY = jumpImpulse;
                    birdAngle = MAX_TILT_UP;
                    if (assets.sFlap != null) assets.sFlap.play();
                }
                break;

            case GAME_OVER:
                if (pressed) {
                    resetGame();
                }
                break;
        }
    }

    /** Cộng điểm khi chim vượt qua mép phải của cặp ống */
    private void scoreWhenPassed() {
        for (int i = 0; i < pipeManager.pipes.size; i++) {
            PipePair p = pipeManager.pipes.get(i);
            float triggerX = p.x + p.width;
            if (!p.passed && birdX > triggerX) {
                p.passed = true;
                score++;
                if (assets.sScore != null) assets.sScore.play();
                if (hud != null) hud.setScore(score);
                Gdx.app.log("Score", "score = " + score);
            }
        }
    }

    /** Va chạm chim với ống */
    private void checkCollision() {
        if (HARDER_COLLISION) {
            // Dựng polygon hình chữ nhật cho từng ống
            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);

                // Bottom rect -> polygon
                float[] rb = tmpPolyBottom.getVertices();
                rb[0] = p.bottomRect.x;                       rb[1] = p.bottomRect.y;
                rb[2] = p.bottomRect.x + p.bottomRect.width;  rb[3] = p.bottomRect.y;
                rb[4] = p.bottomRect.x + p.bottomRect.width;  rb[5] = p.bottomRect.y + p.bottomRect.height;
                rb[6] = p.bottomRect.x;                       rb[7] = p.bottomRect.y + p.bottomRect.height;
                tmpPolyBottom.setVertices(rb);

                // Top rect → polygon
                float[] rt = tmpPolyTop.getVertices();
                rt[0] = p.topRect.x;                          rt[1] = p.topRect.y;
                rt[2] = p.topRect.x + p.topRect.width;        rt[3] = p.topRect.y;
                rt[4] = p.topRect.x + p.topRect.width;        rt[5] = p.topRect.y + p.topRect.height;
                rt[6] = p.topRect.x;                          rt[7] = p.topRect.y + p.topRect.height;
                tmpPolyTop.setVertices(rt);

                if (Intersector.overlapConvexPolygons(birdPoly, tmpPolyBottom) ||
                    Intersector.overlapConvexPolygons(birdPoly, tmpPolyTop)) {
                    enterState(State.GAME_OVER);
                    if (assets.sHit != null) assets.sHit.play();
                    return;
                }
            }
        } else {
            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);
                if (Intersector.overlaps(birdCircle, p.topRect) || Intersector.overlaps(birdCircle, p.bottomRect)) {
                    enterState(State.GAME_OVER);
                    if (assets.sHit != null) assets.sHit.play();
                    return;
                }
            }
        }
    }

    /** Đưa game về trạng thái READY, reset điểm và ống */
    private void resetGame() {
        birdY = V_HEIGHT * 0.5f;
        birdAngle = 0f;
        velocityY = 0f;

        state = State.READY;
        readyBlinkTime = 0f;

        groundX1 = 0f;
        groundX2 = V_WIDTH;

        score = 0;
        if (hud != null) {
            hud.reset();
            hud.setScore(0);
        }

        resetDifficultyAndChallenge();

        pipeManager.reset(1100f);
        pipeManager.setPaused(true);

        if (assets.bgDay != null && assets.bgNight != null) {
            if (MathUtils.randomBoolean()) {
                currentBg = assets.bgDay;
                nextBg = assets.bgNight;
            } else {
                currentBg = assets.bgNight;
                nextBg = assets.bgDay;
            }
        }

        bgX1 = 0f; bgX2 = V_WIDTH;
        fading = false; fadeT = 0f;
        nextFadeScore = FADE_STEP;

        enterState(state);
    }


    /** Vẽ toàn bộ ống (cap & body) theo rectangles từ PipeManager */
    private void drawPipes() {
        if (assets.pipeBodyUp == null || assets.pipeBodyDown == null ||
            assets.pipeCapUp == null || assets.pipeCapDown == null) return;

        for (int i = 0; i < pipeManager.pipes.size; i++) {
            PipePair p = pipeManager.pipes.get(i);

            // Tính chiều cao nắp theo bề rộng ống (giữ tỉ lệ texture)
            float capBase = Math.max(1f, Math.round(assets.getCapHeightForWidth(p.width)));

            // Ống dưới
            float bottomCapH  = Math.min(capBase, p.bottomRect.height);
            float bottomBodyH = Math.max(0f, p.bottomRect.height - bottomCapH);

            if (bottomBodyH > 0f) {
                batch.draw(assets.pipeBodyUp, p.bottomRect.x, p.bottomRect.y, p.bottomRect.width, bottomBodyH);
            }
            float bottomCapY = p.bottomRect.y + bottomBodyH;
            batch.draw(assets.pipeCapUp, p.bottomRect.x, bottomCapY, p.bottomRect.width, bottomCapH);

            // Ống trên
            float topCapH  = Math.min(capBase, p.topRect.height);
            float topBodyH = Math.max(0f, p.topRect.height - topCapH);

            batch.draw(assets.pipeCapDown, p.topRect.x, p.topRect.y, p.topRect.width, topCapH);
            if (topBodyH > 0f) {
                float topBodyY = p.topRect.y + topCapH;
                batch.draw(assets.pipeBodyDown, p.topRect.x, topBodyY, p.topRect.width, topBodyH);
            }
        }
    }

    /** Vẽ chim với animation (nếu có), đồng bộ polygon xoay để collision. */
    private void drawBird() {
        TextureRegion current = (assets.birdAnim != null)
                ? assets.birdAnim.getKeyFrame(birdAnimTime, true)
                : null;

        if (current != null) {
            float bw = current.getRegionWidth();
            float bh = current.getRegionHeight();

            // Nếu frame thay đổi kích thước: cập nhật polygon
            if (bw != birdW || bh != birdH) {
                birdW = bw; birdH = bh;
                birdPoly.setVertices(new float[]{0, 0, birdW, 0, birdW, birdH, 0, birdH});
                birdPoly.setOrigin(birdW / 2f, birdH / 2f);
            }

            float drawX = birdX - bw / 2f;
            float drawY = birdY - bh / 2f;
            batch.draw(current, drawX, drawY, bw / 2f, bh / 2f, bw, bh, 1f, 1f, birdAngle);

            // Cập nhật polygon để khớp sprite vẽ
            birdPoly.setPosition(drawX, drawY);
            birdPoly.setRotation(birdAngle);

        } else {
            float drawX = birdX - birdW / 2f;
            float drawY = birdY - birdH / 2f;
            birdPoly.setPosition(drawX, drawY);
            birdPoly.setRotation(birdAngle);
        }
    }

    private float getPipeSpeed() {
        if (pipeManager != null && pipeManager.pipes.size > 0) {
            return pipeManager.pipes.get(0).speed;
        }
        return FALLBACK_PIPE_SPEED;
    }

    private int getCurrentScore() {
        return (hud != null) ? hud.getScore() : 0;
    }

    private DiffPhase phaseForScore(int s) {
        if (s >= 50) return DiffPhase.P4;   // Khó nhất
        if (s >= 35) return DiffPhase.P3;
        if (s >= 20) return DiffPhase.P2;
        if (s >= 10) return DiffPhase.P1;
        return DiffPhase.P0;
    }

    private void applyBaselineForPhase(DiffPhase ph) {
        switch(ph) {
            case P0: baselineSpeed = 240f; baselineGap = 240f; break;
            case P1: baselineSpeed = 290f; baselineGap = 210f; break;
            case P2: baselineSpeed = 340f; baselineGap = 190f; break;
            case P3: baselineSpeed = 390f; baselineGap = 170f; break;
            case P4: baselineSpeed = 440f; baselineGap = 150f; break;
        }
    }

    private void syncPipeParams() {
        float gap = Math.max(MIN_GAP, baselineGap + challengeGapPenalty);
        float speed = Math.min(MAX_SPEED, baselineSpeed + challengeSpeedBonus);
        if (pipeManager != null) {
            pipeManager.setGlobalGap(gap);
            pipeManager.setGlobalSpeed(speed);
        }
    }

    private void maybeStartChallenge(int currentScore) {
        if (challenge != Challenge.NONE) return;    // đang chạy
        if (cooldownTimer > 0f) return;             // đang nghỉ
        if (currentScore < nextChallengeAt) return;

        // Chọn challenge ngẫu nhiên (trừ NONE)
        int pick = MathUtils.random(1, 4);
        challenge = Challenge.values()[pick];
        Gdx.app.log("Challenge", "START: " + challenge.name());

        challengeTimer = challengeDuration;
        challengeSpeedBonus = 0f;
        challengeGapPenalty = 0f;
        gravityOscAmp = 0f;
        windT = 0f;

        switch (challenge) {
            case NONE:
                break;
            case WIND:
                gravityOscAmp = 350f;
                break;
            case SMALL_GAP:
                challengeGapPenalty = -70f;
                break;
            case QUICK:
                challengeSpeedBonus = +100f;
                break;
            case DARK:
                // Chỉ render overlay tối, không đổi tham số
                break;
        }

        nextChallengeAt += 15;
    }

    private void updateChallenge(float delta) {
        if (challenge == Challenge.NONE) {
            if (cooldownTimer > 0f) cooldownTimer -= delta;
            return;
        }

        challengeTimer -= delta;

        // WIND: dao động gió theo thời gian
        if (challenge == Challenge.WIND) {
            windT += delta;
        }

        if (challengeTimer <= 0f) {
            challenge = Challenge.NONE;
            challengeSpeedBonus = 0f;
            challengeGapPenalty = 0f;
            gravityOscAmp = 0f;
            windT = 0f;
            cooldownTimer = challengeCooldown;
            Gdx.app.log("Challenge", "END!!!");
        }
    }

    /** Reset toàn bộ hệ thống độ khó & challenge về mặc định */
    private void resetDifficultyAndChallenge() {
        // Baseline về pha đầu
        phase = DiffPhase.P0;
        applyBaselineForPhase(phase); // đặt baselineSpeed / baselineGap

        // Tắt mọi challenge & đồng hồ
        challenge = Challenge.NONE;
        challengeTimer = 0f;
        cooldownTimer = 0f;
        nextChallengeAt = 15;

        // Bỏ mọi hiệu ứng cộng/trừ
        challengeSpeedBonus = 0f;
        challengeGapPenalty = 0f;
        gravityOscAmp = 0f;
        windT = 0f;

        // Đẩy lại tham số chuẩn xuống PipeManager NGAY LÚC NÀY
        syncPipeParams();

        Gdx.app.log("Challenge", "RESET!!!");
    }

    /** Trợ giúp chuyển state để pause/resume ống chuẩn */ 
    private void enterState(State newState) {
        this.state = newState;
        if (newState == State.PLAYING) {
            pipeManager.setPaused(false);
        } else {
            pipeManager.setPaused(true);
        }
    }

    @Override public void resize(int width, int height) { viewport.update(width, height, true); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override 
    public void dispose() {
        if (batch != null) batch.dispose();
        if (assets != null) assets.dispose();
    }
}