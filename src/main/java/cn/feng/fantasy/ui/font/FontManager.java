package cn.feng.fantasy.ui.font;

/**
 * @author ChengFeng
 * @since 2026/1/1
 **/
public class FontManager {
    public static FontRenderer quicksand;
    public static FontRenderer noto;
    public static FontRenderer playwrite;

    public static void initialize() {
        quicksand = new FontRenderer("quicksand");
        noto = new FontRenderer("noto");
        playwrite = new FontRenderer("playwrite");
    }
}
