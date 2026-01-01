package cn.feng.fantasy.util.render.shader;

import cn.feng.fantasy.util.Util;
import cn.feng.fantasy.util.render.RenderUtil;

import java.awt.*;

/**
 * @author ChengFeng
 * @since 2025/12/14
 **/
public class ShaderUtil extends Util {
    private static Shader varyingRoundRectShader;
    private static Shader roundRectShader;

    public static void initialize() {
        varyingRoundRectShader = new Shader("varyingroundrect.frag");
        roundRectShader = new Shader("roundrect.frag");
    }

    public static void drawVaryingRoundRect(float x, float y, float width, float height, float radiusTL, float radiusTR, float radiusBR, float radiusBL, Color color) {
        int scale = getScale();
        RenderUtil.startBlend();
        varyingRoundRectShader.load();
        varyingRoundRectShader.setUniformf("rectSize", width * scale, height * scale);
        varyingRoundRectShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        varyingRoundRectShader.setUniformf("radius", radiusTL * scale, radiusTR * scale, radiusBR * scale, radiusBL * scale);
        Shader.drawQuads(x * scale, y * scale, width * scale, height * scale);
        varyingRoundRectShader.unload();
        RenderUtil.endBlend();
    }

    public static void drawRoundRect(float x, float y, float width, float height, float radius, Color color) {
        int scale = getScale();
        RenderUtil.startBlend();
        roundRectShader.load();
        roundRectShader.setUniformf("rectSize", width / scale, height / scale);
        roundRectShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f,  color.getAlpha() / 255f);
        roundRectShader.setUniformf("radius", radius / scale);
        Shader.drawQuads(x / scale, y / scale, width / scale, height / scale);
        roundRectShader.unload();
        RenderUtil.endBlend();
    }
}
