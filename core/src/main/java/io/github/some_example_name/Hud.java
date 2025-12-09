package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;

public class Hud {
    private final Assets assets;
    private final BitmapFont font;
    
    private int score = 0;
    private int bestScore = 0;

    private final Preferences prefs;
    
    private float outlineBase = 4f;
    private float clampMin = 0.8f;

    public Hud(Assets assets) {
        this.assets = assets;
        this.font = assets.font;
        this.font.getData().setScale(1f);
        this.font.setColor(Color.WHITE);

        prefs = Gdx.app.getPreferences("flappy_prefs");
        bestScore = prefs.getInteger("bestScore", 0);
    }

    public void addScore(int amount) {
        score += amount;
        if (score > bestScore) {
            bestScore = score;
            prefs.putInteger("bestScore", bestScore);
            prefs.flush();
        }
    }

    public void reset() { score = 0; }

    public int getScore() { return score; }
    public int getBestScore() { return bestScore; }

    public void setScore(int s) {
        this.score = s;
        if (score > bestScore) {
            bestScore = score;
            prefs.putInteger("bestScore", bestScore);
            prefs.flush();
        }
    }

    public void renderScoreOutlined(SpriteBatch batch) {
        final float cx = PlayScreen.V_WIDTH * 0.5f;
        final float scoreY = PlayScreen.V_HEIGHT - 60f;

        drawOutlinedWithScale(batch, String.valueOf(score), cx, scoreY, 2f, Align.center);
        drawOutlinedWithScale(batch,
                            "BEST: " + bestScore,
                            PlayScreen.V_WIDTH - 20f,
                            PlayScreen.V_HEIGHT - 20f,
                            0.5f,
                            Align.right);
    }

    public void renderReady(SpriteBatch batch) {
        if (assets.getReady != null) {
            float maxW = PlayScreen.V_WIDTH * 0.70f;
            float scale = Math.min(1f, maxW / assets.getReady.getWidth());
            float w = assets.getReady.getWidth() * scale;
            float h = assets.getReady.getHeight() * scale;

            float x = (PlayScreen.V_WIDTH - w) * 0.5f;
            float y = PlayScreen.V_HEIGHT * 0.50f - h * 0.5f;

            batch.draw(assets.getReady, x, y, w, h);
        } else {
            drawOutlinedWithScale(batch,
                                "GET READY",
                                PlayScreen.V_WIDTH * 0.5f,
                                PlayScreen.V_HEIGHT * 0.70f,
                                1.5f,
                                Align.center);
        }
    }

    public void renderGameOver(SpriteBatch batch, int finalScore, float animT) {
        if (assets.gameOver != null) {
            float maxW = PlayScreen.V_WIDTH * 0.80f;
            float scale = Math.min(1f, maxW / assets.gameOver.getWidth());
            float w = assets.gameOver.getWidth() * scale;
            float h = assets.gameOver.getHeight() * scale;

            float x = (PlayScreen.V_WIDTH - w) * 0.5f;
            float y = PlayScreen.V_HEIGHT * 0.70f - h * 0.5f;

            batch.draw(assets.gameOver, x, y, w, h);
        } else {
            Color saved = new Color(font.getColor());
            font.setColor(Color.RED);
            drawOutlinedWithScale(batch, 
                                "GAME OVER",
                                PlayScreen.V_WIDTH * 0.5f,
                                PlayScreen.V_HEIGHT * 0.64f,
                                1f,
                                Align.center);
            font.setColor(saved);
        }
        
        if (assets.scorePanel != null) {
            float maxW = PlayScreen.V_WIDTH * 0.70f;
            float scale = Math.min(1f, maxW / assets.scorePanel.getWidth());
            float panelW = assets.scorePanel.getWidth() * scale;
            float panelH = assets.scorePanel.getHeight() * scale;

            float panelX = (PlayScreen.V_WIDTH - panelW) * 0.5f;

            float basePanelY = PlayScreen.V_HEIGHT * 0.43f - panelH * 0.5f;

            float startPanelY = -panelH;

            float t = MathUtils.clamp(animT, 0f, 1f);
            float smooth = t * t * (3f - 2f * t);

            float panelY = MathUtils.lerp(startPanelY, basePanelY, smooth);

            batch.draw(assets.scorePanel, panelX, panelY, panelW, panelH);

            float scoreCenterX = panelX + panelW * 0.32f; 
            float bestCenterX = panelX + panelW * 0.72f;
            
            float scoreCenterY = panelY + panelH * 0.60f;  
            float bestCenterY  = panelY + panelH * 0.68f; 

            drawOutlinedWithScale(batch,
                    String.valueOf(finalScore),
                    scoreCenterX,
                    scoreCenterY,
                    1.5f,
                    Align.center);

            drawOutlinedWithScale(batch,
                    String.valueOf(bestScore),
                    bestCenterX,
                    bestCenterY,
                    1.0f,
                    Align.center);
        } else {
            drawOutlinedWithScale(batch,
                    "SCORE: " + finalScore + "  |  BEST: " + bestScore,
                    PlayScreen.V_WIDTH * 0.5f,
                    PlayScreen.V_HEIGHT * 0.54f,
                    0.5f,
                    Align.center);
        }
    }

    private void drawOutlinedWithScale(SpriteBatch batch, String text, float x, float y, float scale, int align) {
        float sx = font.getData().scaleX;
        float sy = font.getData().scaleY;
        try {
            font.getData().setScale(scale);
            drawOutlined(batch, text, x, y, align);
        } finally {
            font.getData().setScale(sx, sy);
        }
    }

    private void drawOutlined(SpriteBatch batch, String text, float x, float y, int align) {
        float s = Math.max(clampMin, outlineBase * font.getData().scaleX);

        Color savedColor = new Color(font.getColor());

        font.setColor(Color.BLACK);
        font.draw(batch, text, x - s, y, 0, align, false);
        font.draw(batch, text, x + s, y, 0, align, false);
        font.draw(batch, text, x, y + s, 0, align, false);
        font.draw(batch, text, x, y - s, 0, align, false);
        font.draw(batch, text, x - s, y + s, 0, align, false);
        font.draw(batch, text, x + s, y + s, 0, align, false);
        font.draw(batch, text, x - s, y - s, 0, align, false);
        font.draw(batch, text, x + s, y - s, 0, align, false);

        font.setColor(savedColor);
        font.draw(batch, text, x, y, 0, align, false);
    }
}