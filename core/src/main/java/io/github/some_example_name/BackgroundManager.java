package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;

public class BackgroundManager {
    public Texture currentBg;
    public Texture nextBg;
    public boolean tileable = true;
    public float x1 = 0f, x2;
    public boolean fading = false;
    public float fadeT = 0f;
    public float fadeDuration = 1.5f;       // Thời gian quá trình chuyển đổi nền xảy ra
    private final float viewportWidth;
    private final int FADE_STEP = 15;       // Khoảng điểm số giữa các lần chuyển nền
    private int nextFadeScore = FADE_STEP;

    public BackgroundManager(Texture initial, Texture alt, float viewportWidth) {
        this.viewportWidth = viewportWidth;
        this.currentBg = initial;
        this.nextBg = alt != null ? alt : initial;
        this.x1 = 0f; this.x2 = viewportWidth;
    }

    public void update(float parallaxSpeed, float delta) {
        if (tileable) {
            x1 -= parallaxSpeed * delta;
            x2 -= parallaxSpeed * delta;
            if (x1 + viewportWidth <= 0f) x1 = x2 + viewportWidth;
            if (x2 + viewportWidth <= 0f) x2 = x1 + viewportWidth;
        }
        if (fading) {
            fadeT += delta / fadeDuration;
            if (fadeT >= 1f) {
                fadeT = 1f;
                Texture tmp = currentBg;
                currentBg = nextBg;
                nextBg = tmp;
                fading = false;
                nextFadeScore += FADE_STEP;
            }
        }
    }

    public void maybeTriggerFade(int scoreNow) {
        if (!fading && scoreNow >= nextFadeScore) {
            fading = true;
            fadeT = 0f;
        }
    }

    public boolean isFading() { return fading; }
    public float getFadeAlpha() { return fadeT; }
    public Texture getCurrentBg() { return currentBg; }
    public Texture getNextBg() { return nextBg; }
    public float getX1() { return x1; }
    public float getX2() { return x2; }
    public void resetFade() { nextFadeScore = FADE_STEP; fading = false; fadeT = 0f; }
}
