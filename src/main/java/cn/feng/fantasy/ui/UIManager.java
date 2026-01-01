package cn.feng.fantasy.ui;

import cn.feng.fantasy.Fantasy;
import cn.feng.fantasy.event.annotations.EventTarget;
import cn.feng.fantasy.event.events.EventRender2D;
import cn.feng.fantasy.ui.font.FontColor;
import cn.feng.fantasy.ui.font.FontManager;
import cn.feng.fantasy.util.Util;

import java.awt.*;

/**
 * @author ChengFeng
 * @since 2026/1/1
 **/
public class UIManager extends Util {
    public UIManager() {
        Fantasy.instance.eventManager.register(this);
    }

    @EventTarget
    private void on2D(EventRender2D event) {
        FontColor gradient = FontColor.createGradient(new Color(100, 100, 200), new Color(200, 200, 100), new Color(200, 100, 200), new Color(100, 200, 100));
        FontColor pure = FontColor.createColor(Color.WHITE);
        FontManager.quicksand.drawBlurString("Hello String", 10, 10, 30, 2.5f, true, gradient);
        FontManager.playwrite.drawString("Hello Playwrite", 10, 40, 30, 2f, false, gradient);
        FontManager.noto.drawString("你好中国", 10, 80, 30, 0f, false, pure);
    }
}
