package io.github.some_example_name.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import io.github.some_example_name.MainGame;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        // Tạo cấu hình cửa sổ
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Flappy Bird — LibGDX");
        config.setWindowedMode(980, 730); // Khớp với khung ảo để nhìn "1:1"
        config.useVsync(true);             // Đồng bộ khung hình với màn hình (mượt)
        config.setForegroundFPS(60);       // Đặt FPS mục tiêu (không bắt buộc chính xác)

        // Khởi chạy ứng dụng desktop với game chính
        new Lwjgl3Application(new MainGame(), config);
    }
}