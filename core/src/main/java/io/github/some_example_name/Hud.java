package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.Align;

public class Hud {
    private final Assets assets;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    
    private int score = 0;
    private int bestScore = 0;

    // Preferences để lưu bestScore vĩnh viễn
    private final Preferences prefs;

    public Hud(Assets assets) {
        this.assets = assets;
        this.font = assets.font;
    this.font.getData().setScale(1f); // Scale mặc định cho font
        this.font.setColor(Color.WHITE);

    // Lấy preferences với key "flappy_prefs"
        prefs = Gdx.app.getPreferences("flappy_prefs");
        bestScore = prefs.getInteger("bestScore", 0); // Mặc định = 0
    }

    /** Cộng điểm + cập nhật bestScore */
    public void addScore(int amount) {
        score += amount;
        if(score > bestScore) {
            bestScore = score;
            prefs.putInteger("bestScore", bestScore);
            prefs.flush(); // Lưu ngay
        }
    }

    /** Reset điểm khi restart game */
    public void reset() {
    score = 0;
    }

    public int getScore() { return score; }
    public int getBestScore() { return bestScore; }

    public void renderScoreOutlined(SpriteBatch batch) {
        String text = String.valueOf(score);
        layout.setText(font, text);

        float centerX = PlayScreen.V_WIDTH / 2f;
        float textY = PlayScreen.V_HEIGHT - 60f;

        float x = centerX - layout.width / 2f;
        float y = textY;

        float s = Math.max(1f, layout.height * 0.12f);

        Color saved = new Color(font.getColor());

        font.setColor(Color.BLACK);
        font.draw(batch, text, x - s, y);
        font.draw(batch, text, x + s, y);
        font.draw(batch, text, x, y + s);
        font.draw(batch, text, x, y - s);
        font.draw(batch, text, x - s, y + s);
        font.draw(batch, text, x + s, y + s);
        font.draw(batch, text, x - s, y - s);
        font.draw(batch, text, x + s, y - s);

        font.setColor(saved);
        font.draw(batch, text, x, y);

        font.getData().setScale(0.5f);
        font.draw(
                batch,
                "BEST: " + bestScore,
                PlayScreen.V_WIDTH - 20f,
                PlayScreen.V_HEIGHT - 20f,
                0, Align.right, false);

        font.getData().setScale(2f);
    }

    /** Vẽ HUD (gọi trong PlayScreen.render sau khi vẽ game) */
    public void render(SpriteBatch batch) {
        // Vẽ điểm số hiện tại ở giữa trên màn hình
        font.draw(
            batch,
            String.valueOf(score),
            PlayScreen.V_WIDTH / 2f,
            PlayScreen.V_HEIGHT - 50f,
            0, Align.center, false
        );

        // Vẽ bestScore ở góc phải trên cùng
        font.getData().setScale(0.5f);
        font.draw(
            batch,
            "BEST: " + bestScore,
            PlayScreen.V_WIDTH - 20f,
            PlayScreen.V_HEIGHT - 20f,
            0, Align.right, false
        );

        font.getData().setScale(2f); // Trả lại scale mặc định cho score to
    }

    /** Cho phép set điểm hiện tại trực tiếp (dùng khi logic điểm nằm ở PlayScreen) */
    public void setScore(int s) {
        this.score = s;
        if(score > bestScore) {
            bestScore = score;
            prefs.putInteger("bestScore", bestScore);
            prefs.flush();
        }
    }

    /** Vẽ overlay READY */
    public void renderReady(SpriteBatch batch) {
        float baseScaleX = font.getData().scaleX;
        float baseScaleY = font.getData().scaleY;
        Color baseColor = new Color(font.getColor());

        // Vẽ overlay READY
        font.getData().setScale(1f);
        font.setColor(Color.GOLD);
        font.draw(batch, "GET READY!",
            PlayScreen.V_WIDTH / 2f,
            PlayScreen.V_HEIGHT * 0.8f,
            0, Align.center, false
        );
        font.getData().setScale(baseScaleX, baseScaleY);
        font.setColor(baseColor);
    }

    /** Vẽ overlay GAME_OVER */
    public void renderGameOver(SpriteBatch batch, int finalScore) {
        // Vẽ overlay GAME OVER
        font.getData().setScale(0.5f);
        font.setColor(Color.RED);
        font.draw(batch, "GAME OVER",
            PlayScreen.V_WIDTH / 2f,
            PlayScreen.V_HEIGHT * 0.64f,
            0, Align.center, false);

        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "SCORE: " + finalScore + "  |  BEST: " + bestScore,
            PlayScreen.V_WIDTH / 2f,
            PlayScreen.V_HEIGHT * 0.54f,
            0, Align.center, false);
        font.getData().setScale(1f);
    }
}
