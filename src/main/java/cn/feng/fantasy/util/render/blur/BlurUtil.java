package cn.feng.fantasy.util.render.blur;

import cn.feng.fantasy.util.render.RenderUtil;
import net.minecraft.client.shader.Framebuffer;

/**
 * @author ChengFeng
 * @since 2025/12/31
 **/
public class BlurUtil {
    private static Framebuffer stencilFramebuffer = new Framebuffer(1, 1, false);


    public static void begin() {
        stencilFramebuffer = RenderUtil.createFrameBuffer(stencilFramebuffer);
        stencilFramebuffer.framebufferClear();
        stencilFramebuffer.bindFramebuffer(false);
    }

    public static void renderBlur(int iterations, int offset) {
        stencilFramebuffer.unbindFramebuffer();
        KawaseBlur.renderBlur(stencilFramebuffer.framebufferTexture, iterations, offset);
    }

    /**
     * UI element blur only
     * @param iterations iteration
     * @param offset offset
     */
    public static void renderBloom(int iterations, int offset) {
        stencilFramebuffer.unbindFramebuffer();
        KawaseBloom.renderBlur(stencilFramebuffer.framebufferTexture, iterations, offset);
    }
}
