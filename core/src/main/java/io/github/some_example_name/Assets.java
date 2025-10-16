package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class Assets {
    // Đường dẫn các file tài nguyên
    public String BIRD1_PATH = "bird1.png";
    public String BIRD2_PATH = "bird2.png";
    public String BIRD3_PATH = "bird3.png";
    public String BG_PATH = "bg.png";
    public String GROUND_PATH = "ground.png";
    public String PIPE_TOP_PATH = "pipe_top.png";
    public String PIPE_BOTTOM_PATH = "pipe_bottom.png";
    public String READY_PATH = "get_ready.png";

    public String FLAP_SFX = "sfx/flap.wav";
    public String SCORE_SFX = "sfx/score.wav";
    public String HIT_SFX = "sfx/hit.wav";

    // Texture
    public Texture bird1;
    public Texture bird2;
    public Texture bird3;
    public Texture bg;
    public Texture ground;
    public Texture pipeUp;
    public Texture pipeDown;
    public Texture getReady;
    public Texture white1x1;

    public Sound sFlap;
    public Sound sScore;
    public Sound sHit;

    // Các phần của pipe: cap và body
    public TextureRegion pipeCapUp, pipeCapDown;
    public TextureRegion pipeBodyUp, pipeBodyDown;

    // Tỉ lệ chiều cao cap/chiều rộng pipe
    private float capAspect = 0f;

    public BitmapFont font; // Font dùng cho HUD và điểm số

    public TextureRegion[] birdFrames; // Các frame animation cho bird
    public Animation<TextureRegion> birdAnim; // Animation vỗ cánh

    private boolean loaded = false;

    /** Tải toàn bộ tài nguyên. Gọi đúng 1 lần khi khởi động PlayScreen */
    public void load() {
        if(loaded) return; // Đã load rồi thì không load lại

        if (Gdx.files.internal(READY_PATH).exists()) {
            getReady = new Texture(READY_PATH);
            getReady.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Assets", "get_ready.png not found" + READY_PATH);
        }
        
        bg = new Texture(BG_PATH);
        ground = new Texture(GROUND_PATH);

        // Nạp 2 ảnh pipe top/bottom
        pipeUp = new Texture(PIPE_TOP_PATH);
        pipeDown = new Texture(PIPE_BOTTOM_PATH);
        pipeUp.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pipeDown.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        int wUp = pipeUp.getWidth(), hUp = pipeUp.getHeight();
        int wDn = pipeDown.getWidth(), hDn = pipeDown.getHeight();

        // Bề dày cap trong ảnh (6–8% chiều cao thường đẹp)
        int capPxUp = Math.max(6, Math.round(hUp * 0.07f));
        int capPxDn = Math.max(6, Math.round(hDn * 0.07f));
        capPxUp = Math.min(capPxUp, hUp - 1);
        capPxDn = Math.min(capPxDn, hDn - 1);

        // Ảnh pipe hướng lên: cap ở trên cùng
        pipeCapUp = new TextureRegion(pipeUp, 0, hUp - capPxUp, wUp, capPxUp);
        pipeBodyUp = new TextureRegion(pipeUp, 0, 0, wUp, hUp - capPxUp);

        // Ảnh pipe hướng xuống: cap ở dưới cùng
        pipeCapDown = new TextureRegion(pipeDown, 0, 0, wDn, capPxDn);
        pipeBodyDown = new TextureRegion(pipeDown, 0, capPxDn, wDn, hDn - capPxDn);

        // Tỉ lệ H/W để suy ra chiều cao cap theo bề rộng ống khi vẽ
        capAspect = capPxUp / (float) wUp;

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

        // Nếu không có frame nào thì không tạo animation, PlayScreen sẽ tự fallback sang vẽ hình tròn
        if (frames.size == 0) {
            Gdx.app.error("Assets", "Không tìm thấy bird1.png/bird2.png/bird3.png trong assets/");
            birdFrames = null;
            birdAnim = null;
        } else {
            birdFrames = frames.toArray(TextureRegion.class);
            birdAnim = new Animation<TextureRegion>(0.08f, birdFrames);
            birdAnim.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);
        }

        // Sound
        sFlap = Gdx.audio.newSound(Gdx.files.internal(FLAP_SFX));
        sScore = Gdx.audio.newSound(Gdx.files.internal(SCORE_SFX));
        sHit = Gdx.audio.newSound(Gdx.files.internal(HIT_SFX));

        // Font
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("assets/04B_19__.TTF"));
        FreeTypeFontGenerator.FreeTypeFontParameter p =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        p.size = 60;    
        p.color = Color.WHITE;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS;  
        p.magFilter = Texture.TextureFilter.Linear;     
        p.minFilter = Texture.TextureFilter.Linear;

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        white1x1 = new Texture(pm);
        pm.dispose();

        font = gen.generateFont(p);
        gen.dispose();

        loaded = true;
        Gdx.app.log("Assets", "Loaded textures and sounds successfully");
    }

    public float getCapHeightForWidth(float pipeWorldWidth) {
        return Math.max(1f, capAspect * pipeWorldWidth);
    }


    /** Giải phóng tài nguyên khi không dùng nữa */
    public void dispose() {
        // Giải phóng các texture
        if (bird1 != null) { bird1.dispose(); bird1 = null; }
        if (bird2 != null) { bird2.dispose(); bird2 = null; }
        if (bird3 != null) { bird3.dispose(); bird3 = null; }

        if(bg != null) {
            bg.dispose();
            bg = null;
        }
        
        if(ground != null) {
            ground.dispose();
            ground = null;
        }

        if(pipeUp != null) {
            pipeUp.dispose();
            pipeUp = null;
        }

        if(pipeDown != null) {
            pipeDown.dispose();
            pipeDown = null;
        }

        if(getReady != null) {
            getReady.dispose();
            getReady = null;
        }

        if(white1x1 != null) {
            white1x1.dispose();
            white1x1 = null;
        }

        // Giải phóng các âm thanh
        if(sFlap != null) {
            sFlap.dispose();
            sFlap = null;
        }

        if(sScore != null) {
            sScore.dispose();
            sScore = null;
        }

        if(sHit != null) {
            sHit.dispose();
            sHit = null;
        }
    
        // Giải phóng font
        if(font != null) {
            font.dispose();
            font = null;
        }

        loaded = false;
        Gdx.app.log("Assets", "Disposed all assets");
    }

    // Tiện kiểm tra trong PlayScreen
    public boolean isLoaded() {
        return loaded;
    }
}
