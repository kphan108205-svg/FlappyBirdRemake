package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Vector2;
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
    public static final float V_WIDTH  = 980f;
    public static final float V_HEIGHT = 730f;

    @SuppressWarnings("unused")
    private final MainGame game;

    private OrthographicCamera camera;
    private Viewport viewport;

    private SpriteBatch batch;
    private Assets assets;
    private Hud hud;

    private BirdManager bird;
    private final float gravity = -1400f;

    private static final boolean HARDER_COLLISION = true;

    private final Polygon tmpPolyBottom = new Polygon(new float[8]);
    private final Polygon tmpPolyTop = new Polygon(new float[8]);

    private boolean bgTileable      = true;
    private float bgParallaxRatio = 0.25f;

    private BackgroundManager backgroundMgr;

    private final float FALLBACK_PIPE_SPEED = 240f;

    private final float groundY = 80f;
    private GroundManager groundMgr;
    private final PipeManager pipeManager;

    private float btnX, btnY, btnW, btnH;
    private final Vector2 touchWorld = new Vector2();

    private int score = 0;

    private float gameOverPanelTime = 0f;
    private final float GAME_OVER_PANEL_DURATION = 0.8f;

    private boolean crashedFromPipe = false;
    private boolean hasLanded = false;

    private boolean transitioningToReady = false;
    private float readyTransitionTime = 0f;
    private final float READY_TRANSITION_DURATION = 1f;
    private float readyStartX, readyStartY;
    private float readyTargetX, readyTargetY;
    private float readyBaseX, readyBaseY;

    private final GameStateManager gsm;

    private float readyBlinkTime = 0f;

    private DifficultyManager difficulty;

    private static final float MIN_GAP   = 150f;
    private static final float MAX_SPEED = 420f;

    public PlayScreen(MainGame game) {
        this.game = game;

        // Camera + viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(V_WIDTH, V_HEIGHT, camera);
        viewport.apply(true);
        camera.position.set(V_WIDTH / 2f, V_HEIGHT / 2f, 0);

        // Batch + assets
        batch   = new SpriteBatch();
        assets  = new Assets();
        assets.load();

        // HUD
        hud = new Hud(assets);

        // Background init (day / night random)
        Texture initCurrentBg;
        Texture initNextBg;
        if (assets.bgDay != null && assets.bgNight != null) {
            if (MathUtils.randomBoolean()) {
                initCurrentBg = assets.bgDay;
                initNextBg    = assets.bgNight;
            } else {
                initCurrentBg = assets.bgNight;
                initNextBg    = assets.bgDay;
            }
        } else {
            initCurrentBg = assets.bgDay != null ? assets.bgDay : assets.bgNight;
            initNextBg    = initCurrentBg;
        }
        backgroundMgr = new BackgroundManager(initCurrentBg, initNextBg, V_WIDTH);

        // Bird size theo frame đầu tiên
        float initBirdW = 34f, initBirdH = 24f;
        if (assets.birdFrames != null && assets.birdFrames.length > 0) {
            TextureRegion fr = assets.birdFrames[0];
            initBirdW = fr.getRegionWidth();
            initBirdH = fr.getRegionHeight();
        }

        // Ground
        groundMgr = new GroundManager(V_WIDTH, groundY);

        // Bird
        bird = new BirdManager(assets, V_WIDTH * 0.5f, V_HEIGHT * 0.5f, initBirdW, initBirdH);
        readyBaseX = 220f;
        readyBaseY = V_HEIGHT * 0.56f;

        // Pipes
        pipeManager = new PipeManager(
                4,
                1100f,
                100f,
                240f,
                240f,
                420f,
                V_WIDTH, V_HEIGHT, groundY
        );
        pipeManager.setPaused(true);

        // Game state manager: bắt đầu ở START
        gsm = new GameStateManager(GameStateManager.State.START);

        // Difficulty
        difficulty = new DifficultyManager();
        difficulty.reset();
        syncPipeParams();

        // Nút Play
        if (assets.btnPlay != null) {
            btnW = assets.btnPlay.getWidth();
            btnH = assets.btnPlay.getHeight();
            float targetW = V_WIDTH * 0.22f;
            float s = Math.min(1f, targetW / btnW);
            btnW *= s;
            btnH *= s;
            btnX = (V_WIDTH - btnW) * 0.5f;
            btnY = groundY + 60f;
        }
    }

    @Override
    public void render(float delta) {
        handleInput();

        if (gsm.isState(GameStateManager.State.PLAYING)) {
            int scoreNowForDiff = getCurrentScore();
            difficulty.updatePhase(scoreNowForDiff);
            difficulty.maybeStartChallenge(scoreNowForDiff);
            difficulty.update(delta);
            syncPipeParams();

            // Gravity + challenge WIND
            float gNow = gravity;
            if (difficulty.getCurrentChallenge() == DifficultyManager.Challenge.WIND &&
                difficulty.getGravityOscAmp() > 0f) {
                gNow += MathUtils.sin(difficulty.getWindT() * 2.2f) * difficulty.getGravityOscAmp();
            }
            bird.update(delta, gNow);

            // Va chạm đất
            if (bird.bottomY() < groundY) {
                bird.y = groundY + bird.radius;

                bird.velocityY = 0f;
                bird.birdAngle = -80f;

                crashedFromPipe = false;
                hasLanded = true;
                
                enterState(GameStateManager.State.GAME_OVER);
                if (assets.sHit != null) assets.sHit.play();
            }

            // Chạm trần
            if (bird.topY() > V_HEIGHT) {
                bird.y = V_HEIGHT - bird.radius;
                if (bird.velocityY > 0f) bird.velocityY = 0f;
            }

            // Pipes + background + ground
            pipeManager.update(delta);

            int scoreNow = getCurrentScore();
            backgroundMgr.maybeTriggerFade(scoreNow);
            float parallaxSpeed = getPipeSpeed() * bgParallaxRatio;
            backgroundMgr.update(parallaxSpeed, delta);

            float s = getPipeSpeed();
            groundMgr.update(s, delta);

            // Score & va chạm pipes
            scoreWhenPassed();
            checkCollision();

        } else if (gsm.isState(GameStateManager.State.READY)) {
            if (transitioningToReady) {
                readyTransitionTime += delta;
                float t = MathUtils.clamp(readyTransitionTime /  READY_TRANSITION_DURATION, 0f, 1f);
                float smoothT = t * t * (3f - 2f * t);

                bird.x = MathUtils.lerp(readyStartX, readyTargetX, smoothT);
                bird.y = MathUtils.lerp(readyStartY, readyTargetY, smoothT);
                bird.birdAngle = MathUtils.lerp(bird.birdAngle, 0f, Math.min(1f, 6f * delta));
            
                if (t >= 1f) {
                    transitioningToReady = false;
                    readyBlinkTime = 0f;
                }
            } else {
                readyBlinkTime += delta;
                bird.x = readyBaseX;
                bird.y = readyBaseY + (float)Math.sin(readyBlinkTime * 2f) * 6f;
                bird.birdAngle = MathUtils.lerp(bird.birdAngle, 0f, Math.min(1f, 3f * delta));
            }

            float drawX = bird.x - bird.width / 2f;
            float drawY = bird.y - bird.height / 2f;
            bird.hitPoly.setPosition(drawX, drawY);
            bird.hitPoly.setRotation(bird.birdAngle);
            bird.hitCircle.set(bird.x, bird.y, bird.radius);

            float s = getPipeSpeed();
            groundMgr.update(s, delta);
        } else if (gsm.isState(GameStateManager.State.START)) {
            readyBlinkTime += delta;
            bird.y = (V_HEIGHT * 0.50f) + (float) Math.sin(readyBlinkTime * 2f) * 6f;
            bird.birdAngle = MathUtils.lerp(bird.birdAngle, 0f, Math.min(1f, 3f * delta));

            float s = getPipeSpeed();
            groundMgr.update(s, delta);
        } else if (gsm.isState(GameStateManager.State.GAME_OVER)) {
            if (crashedFromPipe && !hasLanded) {
                bird.velocityY += gravity * delta;
                bird.y += bird.velocityY * delta;

                if (bird.bottomY() < groundY) {
                    bird.y = groundY + bird.radius;
                    bird.velocityY = 0f;
                    hasLanded = true;
                }
            }

            if (hasLanded) {
                bird.birdAngle -= 40 * delta;
            }

            gameOverPanelTime += delta;
        }

        // Animation frame chim
        bird.animTime += delta;

        Gdx.gl.glClearColor(0.07f, 0.50f, 0.55f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.enableBlending();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        Texture currentBg = backgroundMgr.getCurrentBg();
        Texture nextBg    = backgroundMgr.getNextBg();
        float bgX1        = backgroundMgr.getX1();
        float bgX2        = backgroundMgr.getX2();
        float groundX1    = groundMgr.getX1();
        float groundX2    = groundMgr.getX2();

        // Background
        batch.setColor(1, 1, 1, 1);
        if (currentBg != null) {
            if (bgTileable) {
                batch.draw(currentBg, bgX1, 0f, V_WIDTH, V_HEIGHT);
                batch.draw(currentBg, bgX2, 0f, V_WIDTH, V_HEIGHT);
            } else {
                batch.draw(currentBg, 0f, 0f, V_WIDTH, V_HEIGHT);
            }
        }
        if (backgroundMgr.isFading() && nextBg != null) {
            batch.setColor(1, 1, 1, backgroundMgr.getFadeAlpha());
            if (bgTileable) {
                batch.draw(nextBg, bgX1, 0f, V_WIDTH, V_HEIGHT);
                batch.draw(nextBg, bgX2, 0f, V_WIDTH, V_HEIGHT);
            } else {
                batch.draw(nextBg, 0f, 0f, V_WIDTH, V_HEIGHT);
            }
            batch.setColor(1, 1, 1, 1);
        }

        if (gsm.isState(GameStateManager.State.START)) {
            if (assets.ground != null) {
                batch.draw(assets.ground, groundX1, 0f, V_WIDTH, groundY);
                batch.draw(assets.ground, groundX2, 0f, V_WIDTH, groundY);
            }

            // Logo
            if (assets.titleLogo != null) {
                float maxW = V_WIDTH * 0.70f;
                float w = assets.titleLogo.getWidth();
                float h = assets.titleLogo.getHeight();
                float s = Math.min(1f, maxW / w);
                w *= s;
                h *= s;
                float x = (V_WIDTH - w) * 0.5f;
                float y = V_HEIGHT * 0.70f - h * 0.5f;
                batch.draw(assets.titleLogo, x, y, w, h);
            }

            // Bird
            TextureRegion current = (assets.birdAnim != null)
                    ? assets.birdAnim.getKeyFrame(bird.animTime, true)
                    : null;
            if (current != null) {
                float bw = current.getRegionWidth(), bh = current.getRegionHeight();
                float drawX = bird.x - bw / 2f;
                float drawY = bird.y - bh / 2f;
                batch.draw(current, drawX, drawY, bw / 2f, bh / 2f, bw, bh, 1f, 1f, bird.birdAngle);
            }

            // Nút Play
            if (assets.btnPlay != null)
                batch.draw(assets.btnPlay, btnX, btnY, btnW, btnH);

            batch.end();
            return;
        }

        // Ground
        if (assets.ground != null) {
            if (!gsm.isState(GameStateManager.State.GAME_OVER)) {
                batch.draw(assets.ground, groundX1, 0f, V_WIDTH, groundY);
                batch.draw(assets.ground, groundX2, 0f, V_WIDTH, groundY);
            } else {
                batch.draw(assets.ground, 0f, 0f, V_WIDTH, groundY);
            }
        }

        // Pipes + Bird
        drawPipes();
        drawBird();

        // HUD
        if (hud != null) {
            if (gsm.isState(GameStateManager.State.READY)) {
                hud.renderReady(batch);
                hud.renderScoreOutlined(batch);
            } else if (gsm.isState(GameStateManager.State.PLAYING)) {
                hud.renderScoreOutlined(batch);
            } else if (gsm.isState(GameStateManager.State.GAME_OVER)) {
                float t = MathUtils.clamp(gameOverPanelTime / GAME_OVER_PANEL_DURATION, 0f, 1f);
                hud.renderGameOver(batch, score, t);
            }
        }

        // DARK challenge overlay
        if (gsm.isState(GameStateManager.State.PLAYING) &&
            difficulty.getCurrentChallenge() == DifficultyManager.Challenge.DARK &&
            assets.white1x1 != null) {
            batch.setColor(0f, 0f, 0f, 0.9f);
            batch.draw(assets.white1x1, 0f, 0f, V_WIDTH, V_HEIGHT);
            batch.setColor(1f, 1f, 1f, 1f);
        }

        batch.end();
    }

    private void handleInput() {
        boolean pressed = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.justTouched();

        switch (gsm.getState()) {
            case START:
                if (pressed) {
                    touchWorld.set(Gdx.input.getX(), Gdx.input.getY());
                    viewport.unproject(touchWorld);

                    if ((assets.btnPlay == null) ||
                        (touchWorld.x >= btnX && touchWorld.x <= btnX + btnW &&
                         touchWorld.y >= btnY && touchWorld.y <= btnY + btnH)) {
                        resetDifficultyAndChallenge();
                        
                        pipeManager.reset(1100f);
                        pipeManager.setPaused(true);

                        transitioningToReady = true;
                        readyTransitionTime = 0f;

                        readyStartX = bird.x;
                        readyStartY = bird.y;

                        readyTargetX = readyBaseX;
                        readyTargetY = readyBaseY;

                        bird.velocityY = 0f;
                        bird.birdAngle = 0f;

                        enterState(GameStateManager.State.READY);
                        if (assets.sFlap != null) assets.sFlap.play();
                    }
                }
                break;

            case READY:
                if (transitioningToReady) {
                    break;
                }
                if (pressed) {
                    bird.jump();
                    score = 0;
                    if (hud != null) hud.setScore(0);
                    if (assets.sFlap != null) assets.sFlap.play();

                    pipeManager.setPaused(false);
                    enterState(GameStateManager.State.PLAYING);
                }
                break;

            case PLAYING:
                if (pressed) {
                    bird.jump();
                    if (assets.sFlap != null) assets.sFlap.play();
                }
                break;

            case GAME_OVER:
                if (pressed) {
                    resetGame();
                }
                break;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            difficulty.debugForceChallenge(DifficultyManager.Challenge.WIND);
            Gdx.app.log("DEBUG", "Force challenge: WIND");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            difficulty.debugForceChallenge(DifficultyManager.Challenge.SMALL_GAP);
            Gdx.app.log("DEBUG", "Force challenge: SMALL_GAP");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            difficulty.debugForceChallenge(DifficultyManager.Challenge.QUICK);
            Gdx.app.log("DEBUG", "Force challenge: QUICK");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
            difficulty.debugForceChallenge(DifficultyManager.Challenge.DARK);
            Gdx.app.log("DEBUG", "Force challenge: DARK");
        }
    }

    private void scoreWhenPassed() {
        for (int i = 0; i < pipeManager.pipes.size; i++) {
            PipePair p = pipeManager.pipes.get(i);
            float triggerX = p.x + p.width;
            if (!p.passed && bird.x > triggerX) {
                p.passed = true;
                score++;
                if (assets.sScore != null) assets.sScore.play();
                if (hud != null) hud.setScore(score);
                Gdx.app.log("Score", "score = " + score);
            }
        }
    }

    private void checkCollision() {
        if (HARDER_COLLISION) {
            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);

                float[] rb = tmpPolyBottom.getVertices();
                rb[0] = p.bottomRect.x;
                rb[1] = p.bottomRect.y;
                rb[2] = p.bottomRect.x + p.bottomRect.width;
                rb[3] = p.bottomRect.y;
                rb[4] = p.bottomRect.x + p.bottomRect.width;
                rb[5] = p.bottomRect.y + p.bottomRect.height;
                rb[6] = p.bottomRect.x;
                rb[7] = p.bottomRect.y + p.bottomRect.height;
                tmpPolyBottom.setVertices(rb);

                float[] rt = tmpPolyTop.getVertices();
                rt[0] = p.topRect.x;
                rt[1] = p.topRect.y;
                rt[2] = p.topRect.x + p.topRect.width;
                rt[3] = p.topRect.y;
                rt[4] = p.topRect.x + p.topRect.width;
                rt[5] = p.topRect.y + p.topRect.height;
                rt[6] = p.topRect.x;
                rt[7] = p.topRect.y + p.topRect.height;
                tmpPolyTop.setVertices(rt);

                if (Intersector.overlapConvexPolygons(bird.hitPoly, tmpPolyBottom) ||
                    Intersector.overlapConvexPolygons(bird.hitPoly, tmpPolyTop)) {
                    crashedFromPipe = true;
                    hasLanded = false;
                    
                    bird.velocityY = 0f;
                    bird.birdAngle = -80f;

                    enterState(GameStateManager.State.GAME_OVER);
                    if (assets.sHit != null) assets.sHit.play();
                    return;
                }
            }
        } else {
            for (int i = 0; i < pipeManager.pipes.size; i++) {
                PipePair p = pipeManager.pipes.get(i);
                if (Intersector.overlaps(bird.hitCircle, p.topRect) ||
                    Intersector.overlaps(bird.hitCircle, p.bottomRect)) {
                    crashedFromPipe = true;
                    hasLanded = false;

                    bird.velocityY = 0f;
                    bird.birdAngle = -80f;

                    enterState(GameStateManager.State.GAME_OVER);
                    if (assets.sHit != null) assets.sHit.play();
                    return;
                }
            }
        }
    }

    private void resetGame() {
        bird.y = V_HEIGHT * 0.5f;
        bird.birdAngle = 0f;
        bird.velocityY = 0f;

        readyBlinkTime = 0f;

        groundMgr.resetPositions();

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
                backgroundMgr.currentBg = assets.bgDay;
                backgroundMgr.nextBg    = assets.bgNight;
            } else {
                backgroundMgr.currentBg = assets.bgNight;
                backgroundMgr.nextBg    = assets.bgDay;
            }
        }
        backgroundMgr.x1 = 0f;
        backgroundMgr.x2 = V_WIDTH;
        backgroundMgr.resetFade();

        crashedFromPipe = false;
        hasLanded = false;

        enterState(GameStateManager.State.READY);
    }

    private void drawPipes() {
        if (assets.pipeBodyUp == null || assets.pipeBodyDown == null ||
            assets.pipeCapUp  == null || assets.pipeCapDown  == null) return;

        for (int i = 0; i < pipeManager.pipes.size; i++) {
            PipePair p = pipeManager.pipes.get(i);

            float capBase = Math.max(1f, Math.round(assets.getCapHeightForWidth(p.width)));

            // bottom pipe
            float bottomCapH  = Math.min(capBase, p.bottomRect.height);
            float bottomBodyH = Math.max(0f, p.bottomRect.height - bottomCapH);

            if (bottomBodyH > 0f) {
                batch.draw(assets.pipeBodyUp, p.bottomRect.x, p.bottomRect.y,
                           p.bottomRect.width, bottomBodyH);
            }
            float bottomCapY = p.bottomRect.y + bottomBodyH;
            batch.draw(assets.pipeCapUp, p.bottomRect.x, bottomCapY,
                       p.bottomRect.width, bottomCapH);

            // top pipe
            float topCapH  = Math.min(capBase, p.topRect.height);
            float topBodyH = Math.max(0f, p.topRect.height - topCapH);

            batch.draw(assets.pipeCapDown, p.topRect.x, p.topRect.y,
                       p.topRect.width, topCapH);
            if (topBodyH > 0f) {
                float topBodyY = p.topRect.y + topCapH;
                batch.draw(assets.pipeBodyDown, p.topRect.x, topBodyY,
                           p.topRect.width, topBodyH);
            }
        }
    }

    private void drawBird() {
        bird.draw(batch);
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

    // phase/gap/speed handled by DifficultyManager
    private void syncPipeParams() {
        float gap   = Math.max(MIN_GAP, difficulty.getEffectiveGap());
        float speed = Math.min(MAX_SPEED, difficulty.getEffectiveSpeed());
        if (pipeManager != null) {
            pipeManager.setGlobalGap(gap);
            pipeManager.setGlobalSpeed(speed);
        }
    }

    private void resetDifficultyAndChallenge() {
        difficulty.reset();
        syncPipeParams();
        Gdx.app.log("Challenge", "RESET!!!");
    }

    private void enterState(GameStateManager.State newState) {
        gsm.setState(newState);
        if (newState == GameStateManager.State.PLAYING) {
            pipeManager.setPaused(false);
        } else {
            pipeManager.setPaused(true);
        }

        if (newState == GameStateManager.State.GAME_OVER) {
            gameOverPanelTime = 0f;

            if (assets.sWhoosh != null) {
                assets.sWhoosh.play();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void show()   {}
    @Override public void hide()   {}
    @Override public void pause()  {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        if (batch   != null) batch.dispose();
        if (assets  != null) assets.dispose();
    }
}
