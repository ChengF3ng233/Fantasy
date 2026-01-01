package cn.feng.fantasy.ui.font;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author ChengFeng
 * @since 2026/1/1
 **/
public class FontFamily {
    public Font regular;
    public Font bold;

    public FontFamily(String name) {
        InputStream is = this.getClass().getResourceAsStream("/assets/minecraft/fantasy/font/" + name + ".ttf");

        if (is == null) {
            throw new NullPointerException("Font " + name + " not found.");
        }

        try {
            regular = Font.createFont(Font.PLAIN, is);
        } catch (FontFormatException | IOException e) {
            throw new RuntimeException(e);
        }

        InputStream boldIs = this.getClass().getResourceAsStream("/assets/minecraft/fantasy/font/" + name + "-bold.ttf");
        if (boldIs != null) {
            try {
                bold = Font.createFont(Font.PLAIN, boldIs);
            } catch (FontFormatException | IOException e) {
                throw new RuntimeException(e);
            }
        } else bold = regular.deriveFont(Font.BOLD);
    }
}
