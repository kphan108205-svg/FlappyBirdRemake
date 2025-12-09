package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.Pixmap;

public class Assets {
    private static final String BIRD1_PATH = "bird1.png";
    private static final String BIRD2_PATH = "bird2.png";
    private static final String BIRD3_PATH = "bird3.png";
    private static final String BG_DAY_PATH = "bg_day.png";
    private static final String BG_NIGHT_PATH = "bg_night.png";
    private static final String GROUND_PATH = "ground.png";
    private static final String PIPE_TOP_PATH = "pipe_top.png";
    private static final String PIPE_BOTTOM_PATH = "pipe_bottom.png";
    private static final String READY_PATH = "get_ready.png";
    private static final String GAME_OVER_PATH = "game_over.png";
    private static final String TITlE_LOGO_PATH = "flappy_bird.png";
    private static final String PLAY_BTN_PATH = "btn_play.png";
    private static final String SCORE_PANEL_PATH = "score_panel.png";

    private static final String FLAP_SFX = "sfx/flap.wav";
    private static final String SCORE_SFX = "sfx/score.wav";
    private static final String HIT_SFX = "sfx/hit.wav";
    private static final String WHOOSH_SFX = "sfx/whoosh.wav";

    private static final String FONT_TTF = "04B_19__.TTF";

    public Texture bird1, bird2, bird3;
    public Texture bgDay, bgNight, ground;
    public Texture pipeUp, pipeDown;
    public Texture getReady, gameOver;
    public Texture titleLogo, btnPlay;
    public Texture scorePanel;
    public Texture white1x1;

    public Sound sFlap, sScore, sHit, sWhoosh;

    public TextureRegion pipeCapUp, pipeCapDown;
    public TextureRegion pipeBodyUp, pipeBodyDown;

    private float capAspect = 0f;

    public BitmapFont font;

    public TextureRegion[] birdFrames;
    public Animation<TextureRegion> birdAnim;

    private boolean loaded = false;
    public void load() {
        if (loaded) return;

        if (Gdx.files.internal(READY_PATH).exists()) {
            getReady = new Texture(READY_PATH);
            getReady.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "Not found: " + READY_PATH);
        }

        if (Gdx.files.internal(SCORE_PANEL_PATH).exists()) {
            scorePanel = new Texture(SCORE_PANEL_PATH);
            scorePanel.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "Not found: " + SCORE_PANEL_PATH);
        }

        if (Gdx.files.internal(GAME_OVER_PATH).exists()) {
            gameOver = new Texture(GAME_OVER_PATH);
            gameOver.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "Not found: " + GAME_OVER_PATH);
        }

        if (Gdx.files.internal(PLAY_BTN_PATH).exists()) {
            btnPlay = new Texture(PLAY_BTN_PATH);
            btnPlay.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "Not found: " + PLAY_BTN_PATH);
        }

        if (Gdx.files.internal(TITlE_LOGO_PATH).exists()) {
            titleLogo = new Texture(TITlE_LOGO_PATH);
            titleLogo.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "Not found: " + TITlE_LOGO_PATH);
        }

        // background / ground
        if (Gdx.files.internal(BG_DAY_PATH).exists()) {
            bgDay = new Texture(BG_DAY_PATH);
            bgDay.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        } else {
            Gdx.app.log("Assets", "Not found: " + BG_DAY_PATH);
        }

        if (Gdx.files.internal(BG_NIGHT_PATH).exists()) {
            bgNight = new Texture(BG_NIGHT_PATH);
            bgNight.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        } else {
            Gdx.app.log("Assets", "Not found: " + BG_NIGHT_PATH);
        }

        if (Gdx.files.internal(GROUND_PATH).exists()) {
            ground = new Texture(GROUND_PATH);
            ground.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "Not found: " + GROUND_PATH);
        }

        // pipe textures
        if (Gdx.files.internal(PIPE_TOP_PATH).exists()) {
            pipeUp = new Texture(PIPE_TOP_PATH);
            pipeUp.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.error("Assets", "Not found: " + PIPE_TOP_PATH);
        }

        if (Gdx.files.internal(PIPE_BOTTOM_PATH).exists()) {
            pipeDown = new Texture(PIPE_BOTTOM_PATH);
            pipeDown.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.error("Assets", "Not found: " + PIPE_BOTTOM_PATH);
        }

        if (pipeUp != null && pipeDown != null) {
            final int wUp = pipeUp.getWidth(), hUp = pipeUp.getHeight(); 
            final int wDn = pipeDown.getWidth(), hDn = pipeDown.getHeight();

            int capPxUp = Math.max(6, Math.round(hUp * 0.07f));
            int capPxDn = Math.max(6, Math.round(hDn * 0.07f));
            capPxUp = Math.min(capPxUp, hUp - 1);
            capPxDn = Math.min(capPxDn, hDn - 1);

            pipeCapUp = new TextureRegion(pipeUp, 0, hUp - capPxUp, wUp, capPxUp);
            pipeBodyUp = new TextureRegion(pipeUp, 0, 0, wUp, hUp - capPxUp);

            pipeCapDown = new TextureRegion(pipeDown, 0, 0, wDn, capPxDn);
            pipeBodyDown = new TextureRegion(pipeDown, 0, capPxDn, wDn, hDn - capPxDn);

            capAspect = (wUp > 0) ? (capPxUp / (float) wUp) : 0f;
        }

        // bird frames
        Array<TextureRegion> frames = new Array<>();
        if (Gdx.files.internal(BIRD1_PATH).exists()) {
            bird1 = new Texture(BIRD1_PATH);
            frames.add(new TextureRegion(bird1));
        }
        if (Gdx.files.internal(BIRD2_PATH).exists()) {
            bird2 = new Texture(BIRD2_PATH);
            frames.add(new TextureRegion(bird2));
        }
        if (Gdx.files.internal(BIRD3_PATH).exists()) {
            bird3 = new Texture(BIRD3_PATH);
            frames.add(new TextureRegion(bird3));
        }

        if (frames.size == 0) {
            Gdx.app.error("Assets", "Not found: bird1.png/bird2.png/bird3.png");
            birdFrames = null;
            birdAnim = null;
        } else {
            birdFrames = frames.toArray(TextureRegion.class);
            birdAnim = new Animation<TextureRegion>(0.08f, birdFrames);
            birdAnim.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);
        }

        // sounds
        try { sFlap = Gdx.audio.newSound(Gdx.files.internal(FLAP_SFX)); } catch (Exception e) { Gdx.app.error("Assets", "Not found: " + FLAP_SFX); }
        try { sScore = Gdx.audio.newSound(Gdx.files.internal(SCORE_SFX)); } catch (Exception e)  {Gdx.app.error("Assets", "Not found: " + SCORE_SFX);}
        try { sHit = Gdx.audio.newSound(Gdx.files.internal(HIT_SFX)); } catch (Exception e) { Gdx.app.error("Assets", "Not found: " + HIT_SFX); }
        try { sWhoosh= Gdx.audio.newSound(Gdx.files.internal(WHOOSH_SFX)); } catch (Exception e) { Gdx.app.error("Assets", "Not found: " + WHOOSH_SFX); }

        // font
        if (Gdx.files.internal(FONT_TTF).exists()) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_TTF));
            FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.size = 60;
            p.color = Color.WHITE;
            p.magFilter = Texture.TextureFilter.Linear;
            p.minFilter = Texture.TextureFilter.Linear;
            font = gen.generateFont(p);
            gen.dispose();
        } else {
            Gdx.app.log("Assets", "TTF not found");
            font = new BitmapFont();
        }

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        white1x1 = new Texture(pixmap);
        pixmap.dispose();

        loaded = true;
        Gdx.app.log("Assets", "Loaded textures, sounds and font");
    }

    public float getCapHeightForWidth(float pipeWorldWidth) {
        return (capAspect > 0f) ? Math.max(1f, capAspect * pipeWorldWidth) : 1f;
    }
    public boolean isLoaded() {
        return loaded;
    }
    public void dispose() {
        // dispose textures
        if (bird1 != null) { bird1.dispose(); bird1 = null; }
        if (bird2 != null) { bird2.dispose(); bird2 = null; }
        if (bird3 != null) { bird3.dispose(); bird3 = null; }

        // background/ground
        if (bgDay != null) { bgDay.dispose(); bgDay = null; }
        if (bgNight != null) { bgNight.dispose(); bgNight = null; }
        if (ground != null) { ground.dispose(); ground = null; }

        // pipes
        if (pipeUp != null) { pipeUp.dispose(); pipeUp = null; }
        if (pipeDown != null) { pipeDown.dispose(); pipeDown = null; }

        // overlays / UI
        if (getReady != null) { getReady.dispose(); getReady = null; }
        if(gameOver != null) { gameOver.dispose(); gameOver = null; }
        if (btnPlay != null) { btnPlay.dispose(); btnPlay = null; }
        if (titleLogo != null) { titleLogo.dispose(); titleLogo = null; }
        if (scorePanel != null) { scorePanel.dispose(); titleLogo = null; }

        // sounds
        if (sFlap != null) { sFlap.dispose(); sFlap = null; }
        if (sScore != null) { sScore.dispose(); sScore = null; }
        if (sHit != null) { sHit.dispose(); sHit = null; }
        if (sWhoosh != null) { sWhoosh.dispose(); sWhoosh = null; }
    
        // font
        if (font != null) { font.dispose(); font = null; }

        if (white1x1 != null) { white1x1.dispose(); white1x1 = null; }

        loaded = false;
        Gdx.app.log("Assets", "Disposed all assets");
    }

    
}
