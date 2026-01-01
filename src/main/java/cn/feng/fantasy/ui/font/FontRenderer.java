package cn.feng.fantasy.ui.font;

import cn.feng.fantasy.util.Util;
import cn.feng.fantasy.util.render.shader.Shader;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.awt.image.WritableRaster;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

import static org.lwjgl.opengl.GL11.*;

/**
 * @author ChengFeng
 * @since 2026/1/1
 **/
public class FontRenderer extends Util {
    private final Map<StringIdentity, StringCache> stringCache;
    private final FontFamily family; // To automatically choose font style, we'd like to use font family.
    private static final Shader gradientMaskShader = new Shader("gradientmask.frag");

    public FontRenderer(String name) {
        family = new FontFamily(name);
        stringCache = new HashMap<>();
    }

    /**
     * The width of specific text in pixels.
     */
    public int getWidth(String text, float size, float blur, boolean bold) {
        return getCache(text, size, blur, bold).image().getWidth();
    }

    /**
     * The height of specific text in pixels.
     */
    public int getHeight(String text, float size, float blur, boolean bold) {
        return getCache(text, size, blur, bold).image().getHeight();
    }

    /**
     * Draw a blurry string.
     */
    public void drawBlurString(String text, float x, float y, float size, float blur, boolean bold, FontColor color) {
        drawString(text, x, y, size, blur, bold, color);
        drawString(text, x, y, size, 0f, bold, color);
    }

    /**
     * Draw a string with shadow.
     */
    public void drawStringWithShadow(String text, float x, float y, float size, boolean bold, FontColor color) {
        /* If you want shadow, you wouldn't like blur then */
        drawString(text, x + 0.5f, y + 0.5f, size, 0f, bold, color.applyRGB(0, 0, 0));
        drawString(text, x, y, size, 0f, bold, color);
    }

    public void drawString(String text, float x, float y, float size, float blur, boolean bold, FontColor color) {
        StringCache cache = getCache(text, size, blur, bold);
        int width = cache.image().getWidth();
        int height = cache.image().getHeight();

        preDraw();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        boolean pureColor = color.isPureColor();
        Color textColor = pureColor ? color.leftTop() : Color.WHITE;
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        GlStateManager.bindTexture(cache.texture());

        if (!pureColor) {
            gradientMaskShader.load();
            ScaledResolution sr = new ScaledResolution(mc);
            gradientMaskShader.setUniformf("location", x * sr.getScaleFactor(), (mc.displayHeight - (height * sr.getScaleFactor())) - (y * sr.getScaleFactor()));
            gradientMaskShader.setUniformf("rectSize", width * sr.getScaleFactor(), height * sr.getScaleFactor());
            gradientMaskShader.setUniformi("tex", 0);
            gradientMaskShader.setUniformf("color1", color.leftBottom().getRed() / 255f, color.leftBottom().getGreen() / 255f, color.leftBottom().getBlue() / 255f);
            gradientMaskShader.setUniformf("color2", color.leftTop().getRed() / 255f, color.leftTop().getGreen() / 255f, color.leftTop().getBlue() / 255f);
            gradientMaskShader.setUniformf("color3", color.rightBottom().getRed() / 255f, color.rightBottom().getGreen() / 255f, color.rightBottom().getBlue() / 255f);
            gradientMaskShader.setUniformf("color4", color.rightTop().getRed() / 255f, color.rightTop().getGreen() / 255f, color.rightTop().getBlue() / 255f);
        }

        // These fucking vertices must begin with LEFT BOTTOM, otherwise it will render 棍木.
        worldRenderer.pos(x, y + height, 0).tex(0, 1).color(textColor).endVertex();
        worldRenderer.pos(x + width, y + height, 0).tex(1, 1).color(textColor).endVertex();
        worldRenderer.pos(x + width, y, 0).tex(1, 0).color(textColor).endVertex();
        worldRenderer.pos(x, y, 0).tex(0, 0).color(textColor).endVertex();

        tessellator.draw();

        if (!pureColor) {
            gradientMaskShader.unload();
        }

        GlStateManager.bindTexture(0);
        postDraw();
    }

    private StringCache getCache(String text, float size, float blur, boolean bold) {
        StringIdentity id = getId(text, size, blur, bold);
        if (!stringCache.containsKey(id)) {
            generate(text, size, blur, bold);
        }
        return stringCache.get(id);
    }

    /**
     * Setup some states to ensure that the texture will be rendered properly.
     */
    private void preDraw() {
        ScaledResolution sr = new ScaledResolution(mc);
        GlStateManager.scale(1f / sr.getScaleFactor(), 1f / sr.getScaleFactor(), 0); // We'd like to use screen coordinate, not ScaledResolution.
        GlStateManager.enableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    /**
     * Restore Minecraft's fucking gui scale.
     */
    private void postDraw() {
        ScaledResolution sr = new ScaledResolution(mc);
        GlStateManager.scale(sr.getScaleFactor(), sr.getScaleFactor(), 0);
    }

    private void generate(String character, float size, float blur, boolean bold) {
        // Render character to buffered image
        Font font = (bold ? family.bold : family.regular).deriveFont(size);
        FontRenderContext frc = new FontRenderContext(null, true, true);
        TextLayout layout = new TextLayout(character, font, frc);

        Rectangle bounds = layout.getPixelBounds(null, 0, 0);
        int width = bounds.width;
        int height = bounds.height;
        BufferedImage image = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_BYTE_GRAY
        ); // We only need alpha in the bitmap since the color will be decided when rendering.

        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.setFont(font);
        graphics.setColor(Color.WHITE);

        layout.draw(graphics, -bounds.x, -bounds.y);
        graphics.dispose();

        WritableRaster raster = image.getRaster();
        byte[] alpha = ((DataBufferByte) raster.getDataBuffer()).getData();

        // Blur
        if (blur > 0.01f) {
            applyBlur(alpha, width, height, blur);
        }

        // Upload texture
        StringIdentity id = getId(character, size, blur, bold);
        int texture = glGenTextures();
        stringCache.put(id, new StringCache(image, texture));

        ByteBuffer buffer = BufferUtils.createByteBuffer(alpha.length);
        buffer.put(alpha);
        buffer.flip();

        GlStateManager.bindTexture(texture);

        glPixelStorei(GL_UNPACK_ALIGNMENT, 1); // We need this otherwise the image will tilt
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP);

        glTexImage2D(
                GL_TEXTURE_2D,
                0,
                GL_ALPHA,
                width,
                height,
                0,
                GL_ALPHA,
                GL_UNSIGNED_BYTE,
                buffer
        );
    }

    /**
     * Implemented by nanovg
     */
    private void applyBlur(byte[] dst, int w, int h, float blur) {
        if (blur < 0.01f) return;

        float sigma = blur * 0.57735f;
        float alpha = 1.0f - (float) Math.exp(-2.3f / (sigma + 1.0f));

        // blur rows
        for (int x = 0; x < w; x++) {
            float z = 0f;
            // top -> bottom
            for (int y = 0; y < h; y++) {
                int i = y * w + x;
                z += alpha * ((dst[i] & 0xFF) - z);
                dst[i] = (byte) Math.round(z);
            }
            z = 0f;
            // bottom -> top
            for (int y = h - 1; y >= 0; y--) {
                int i = y * w + x;
                z += alpha * ((dst[i] & 0xFF) - z);
                dst[i] = (byte) Math.round(z);
            }
        }

        // blur columns
        for (int y = 0; y < h; y++) {
            float z = 0f;
            // left -> right
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                z += alpha * ((dst[i] & 0xFF) - z);
                dst[i] = (byte) Math.round(z);
            }
            z = 0f;
            // right -> left
            for (int x = w - 1; x >= 0; x--) {
                int i = y * w + x;
                z += alpha * ((dst[i] & 0xFF) - z);
                dst[i] = (byte) Math.round(z);
            }
        }
    }

    private StringIdentity getId(String text, float size, float blur, boolean bold) {
        return new StringIdentity(text, size, blur, bold);
    }
}
