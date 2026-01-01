package cn.feng.fantasy.util.render;

import cn.feng.fantasy.util.Util;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL13;

import static org.lwjgl.opengl.GL11C.*;

/**
 * @author ChengFeng
 * @since 2025/12/14
 **/
public class RenderUtil extends Util {
    public static void startBlend() {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
    }

    public static void endBlend() {
        GlStateManager.disableBlend();
    }

    /**
     * Sometimes colors get messed up in for loops, so we use this method to reset it to allow new colors to be used
     */
    public static void resetColor() {
        GlStateManager.color(1, 1, 1, 1);
    }

    public static void bindTexture(int texture) {
        glBindTexture(GL_TEXTURE_2D, texture);
    }

    public static Framebuffer createFrameBuffer(Framebuffer framebuffer) {
        return createFrameBuffer(framebuffer, false);
    }

    public static Framebuffer createFrameBuffer(Framebuffer framebuffer, boolean depth) {
        if (needsNewFramebuffer(framebuffer)) {
            if (framebuffer != null) {
                framebuffer.deleteFramebuffer();
            }
            return new Framebuffer(mc.displayWidth, mc.displayHeight, depth);
        }
        return framebuffer;
    }

    public static boolean needsNewFramebuffer(Framebuffer framebuffer) {
        return framebuffer == null || framebuffer.framebufferWidth != mc.displayWidth || framebuffer.framebufferHeight != mc.displayHeight;
    }

    public static void drawTexturedRect(int texture, float x, float y, float width, float height) {
        x /= getScale();
        y /= getScale();
        width /= getScale();
        height /= getScale();

        startBlend();

        GlStateManager.bindTexture(texture);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

        glEnable(GL13.GL_MULTISAMPLE);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
        worldrenderer.pos(x, y + height, 0.0D).tex(0, 0).endVertex();
        worldrenderer.pos(x + width, y + height, 0.0D).tex(1, 0).endVertex();
        worldrenderer.pos(x + width, y, 0.0D).tex(1, 1).endVertex();
        worldrenderer.pos(x, y, 0.0D).tex(0, 1).endVertex();
        tessellator.draw();

        glDisable(GL13.GL_MULTISAMPLE);

        endBlend();
    }

    public static void drawTexturedRect(int texture, float x, float y, float width, float height, float u0, float v0, float u1, float v1) {
        startBlend();

        GlStateManager.bindTexture(texture);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

        glEnable(GL13.GL_MULTISAMPLE);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
        worldrenderer.pos(x, y + height, 0.0D).tex(u0, v0).endVertex();
        worldrenderer.pos(x + width, y + height, 0.0D).tex(u1, v0).endVertex();
        worldrenderer.pos(x + width, y, 0.0D).tex(u1, v1).endVertex();
        worldrenderer.pos(x, y, 0.0D).tex(u0, v1).endVertex();
        tessellator.draw();

        glDisable(GL13.GL_MULTISAMPLE);

        endBlend();
    }
}
