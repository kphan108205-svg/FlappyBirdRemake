package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

public class Hud {
    private final Assets assets;
    private final BitmapFont font;
    
    private int score = 0;
    private int bestScore = 0;

    // Lưu best score vào preferences
    private final Preferences prefs;

    // Cấu hình viền
    private float outlineBase = 4f;
    private float clampMin = 0.8f;

    /** Constructor */
    public Hud(Assets assets) {
        this.assets = assets;
        this.font = assets.font;
        this.font.getData().setScale(1f);
        this.font.setColor(Color.WHITE);

        prefs = Gdx.app.getPreferences("flappy_prefs");
        bestScore = prefs.getInteger("bestScore", 0);
    }

    /** Cộng điểm và cập nhật best score */ 
    public void addScore(int amount) {
        score += amount;
        if (score > bestScore) {
            bestScore = score;
            prefs.putInteger("bestScore", bestScore);
            prefs.flush();
        }
    }

    /** Reset điểm về 0 */ 
    public void reset() { score = 0; }

    public int getScore() { return score; }
    public int getBestScore() { return bestScore; }

    /** Set thẳng điểm hiện tại */
    public void setScore(int s) {
        this.score = s;
        if (score > bestScore) {
            bestScore = score;
            prefs.putInteger("bestScore", bestScore);
            prefs.flush();
        }
    }

    /** Vẽ điểm giữa trên + Best ở góc phải trên */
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

    /** Vẽ READY */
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

    /** Vẽ GAME_OVER */
    public void renderGameOver(SpriteBatch batch, int finalScore) {
        if (assets.gameOver != null) {
            float maxW = PlayScreen.V_WIDTH * 0.80f;
            float scale = Math.min(1f, maxW / assets.gameOver.getWidth());
            float w = assets.gameOver.getWidth() * scale;
            float h = assets.gameOver.getHeight() * scale;

            float x = (PlayScreen.V_WIDTH - w) * 0.5f;
            float y = PlayScreen.V_HEIGHT * 0.64f - h * 0.5f;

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
        
        drawOutlinedWithScale(batch,
                            "SCORE: " + finalScore + "  |  BEST: " + bestScore,
                            PlayScreen.V_WIDTH * 0.5f,
                            PlayScreen.V_HEIGHT * 0.54f,
                            0.5f,
                            Align.center);
    }

    /** Vẽ text có viền với scale tạm thời */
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

    /** Vẽ text có viền đen */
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