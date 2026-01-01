package cn.feng.fantasy;

import cn.feng.fantasy.event.EventManager;
import cn.feng.fantasy.module.ModuleManager;
import cn.feng.fantasy.ui.UIManager;
import cn.feng.fantasy.ui.font.FontManager;
import cn.feng.fantasy.util.render.shader.ShaderUtil;

/**
 * @author ChengFeng
 * @since 2025/12/13
 **/
public class Fantasy {
    public static final Fantasy instance = new Fantasy();

    public final String CLIENT_NAME = "Fantasy";
    public EventManager eventManager;
    public ModuleManager moduleManager;
    public UIManager uiManager;

    public void initialize() {
        eventManager = new EventManager();
        moduleManager = new ModuleManager();
        uiManager =  new UIManager();

        moduleManager.initialize();
        ShaderUtil.initialize();
        FontManager.initialize();
    }

    public void stop() {

    }
}
