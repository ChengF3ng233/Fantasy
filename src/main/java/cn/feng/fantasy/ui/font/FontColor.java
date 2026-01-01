package cn.feng.fantasy.ui.font;

import java.awt.*;

/**
 * @author ChengFeng
 * @since 2026/1/1
 **/
public record FontColor(Color leftTop, Color rightTop, Color rightBottom, Color leftBottom) {
    public static FontColor createColor(Color color) {
        return new FontColor(color, color, color, color);
    }

    public static FontColor createGradient(Color leftTop, Color rightTop, Color leftBottom, Color rightBottom) {
        return new FontColor(leftTop, rightTop, leftBottom, rightBottom);
    }

    public FontColor applyOpacity(int alpha) {
        Color newLT = new Color(leftTop.getRed(), leftTop.getGreen(), leftTop.getBlue(), alpha);
        Color newRT = new Color(rightTop.getRed(), rightTop.getGreen(), rightTop.getBlue(), alpha);
        Color newRB = new Color(rightBottom.getRed(), rightBottom.getGreen(), rightBottom.getBlue(), alpha);
        Color newLB = new Color(leftBottom.getRed(), leftBottom.getGreen(), leftBottom.getBlue(), alpha);
        return new FontColor(newLT, newRT, newRB, newLB);
    }

    public FontColor applyRGB(int red, int green, int blue) {
        Color newLT = new Color(red, green, blue, leftTop.getAlpha());
        Color newRT = new Color(red, green, blue, rightTop.getAlpha());
        Color newRB = new Color(red, green, blue, rightBottom.getAlpha());
        Color newLB = new Color(red, green, blue, leftBottom.getAlpha());
        return new FontColor(newLT, newRT, newRB, newLB);
    }

    public boolean isPureColor() {
        return leftTop.equals(leftBottom) && leftBottom.equals(rightTop) && rightTop.equals(rightBottom);
    }
}
