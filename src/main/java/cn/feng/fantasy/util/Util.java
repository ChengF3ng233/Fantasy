package cn.feng.fantasy.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * @author ChengFeng
 * @since 2024/9/16
 **/
public class Util {
    protected static final Minecraft mc = Minecraft.getMinecraft();
    public static final Logger logger = LogManager.getLogger();
    protected static int getScale() {
        return new ScaledResolution(mc).getScaleFactor();
    }
}
