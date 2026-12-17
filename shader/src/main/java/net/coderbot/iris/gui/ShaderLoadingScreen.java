package net.coderbot.iris.gui;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import net.coderbot.iris.Iris;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

/**
 * The "Loading shaders" frame shown while a pipeline is built on the render thread. Each redraw swaps the window's
 * buffers, which also processes its events, so the OS does not report the game as hung. Failures are logged once and
 * never reach the load.
 */
public final class ShaderLoadingScreen {
    private static final long REDRAW_INTERVAL_NS = 50_000_000L;

    private static String title;
    private static long lastDrawNs;

    private ShaderLoadingScreen() {
    }

    public static void begin(String packName) {
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !mc.isCallingFromMinecraftThread() || mc.world == null || mc.fontRenderer == null) {
            return;
        }
        title = I18n.format("iris.shaders.loading", packName);
        draw();
    }

    /** Redraws if the screen is up and the last frame is old enough. */
    public static void pump() {
        if (title != null && System.nanoTime() - lastDrawNs >= REDRAW_INTERVAL_NS) {
            draw();
        }
    }


    public static void end() {
        title = null;
    }

    private static void draw() {
        try {
            drawFrame();
        } catch (Exception e) {
            Iris.logger.warn("Could not draw the shader loading screen", e);
            title = null;
        }
        lastDrawNs = System.nanoTime();
    }

    private static void drawFrame() {
        final Minecraft mc = Minecraft.getMinecraft();
        final ScaledResolution resolution = new ScaledResolution(mc);
        final int width = resolution.getScaledWidth();
        final int height = resolution.getScaledHeight();

        final int drawFramebuffer = GLStateManager.getDrawFramebuffer();
        final int readFramebuffer = GLStateManager.getReadFramebuffer();
        final int program = GLStateManager.getActiveProgram();
        final int activeTexture = GLStateManager.glGetInteger(GL13.GL_ACTIVE_TEXTURE);

        GLStateManager.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GLStateManager.glMatrixMode(GL11.GL_PROJECTION);
        GLStateManager.glPushMatrix();
        GLStateManager.glLoadIdentity();
        GLStateManager.glOrtho(0.0, width, height, 0.0, 1000.0, 3000.0);
        GLStateManager.glMatrixMode(GL11.GL_MODELVIEW);
        GLStateManager.glPushMatrix();
        GLStateManager.glLoadIdentity();
        GLStateManager.glTranslatef(0.0F, 0.0F, -2000.0F);
        try {
            GLStateManager.glUseProgram(0);
            GLStateManager.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
            GLStateManager.glViewport(0, 0, mc.displayWidth, mc.displayHeight);
            GLStateManager.glActiveTexture(GL13.GL_TEXTURE1);
            GLStateManager.glDisable(GL11.GL_TEXTURE_2D);
            GLStateManager.glActiveTexture(GL13.GL_TEXTURE0);
            GLStateManager.glEnable(GL11.GL_TEXTURE_2D);
            GLStateManager.glDisable(GL11.GL_DEPTH_TEST);
            GLStateManager.glDisable(GL11.GL_LIGHTING);
            GLStateManager.glDisable(GL11.GL_FOG);
            GLStateManager.glDisable(GL11.GL_CULL_FACE);
            GLStateManager.glDisable(GL11.GL_SCISSOR_TEST);
            GLStateManager.glEnable(GL11.GL_BLEND);
            GLStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
            GLStateManager.glColorMask(true, true, true, true);

            Gui.drawRect(0, 0, width, height, 0xFF101010);
            GLStateManager.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            drawCentered(mc, title, width, height / 2 - 10, 0xFFFFFF);
            GLStateManager.updateDisplay();
        } finally {
            GLStateManager.glMatrixMode(GL11.GL_PROJECTION);
            GLStateManager.glPopMatrix();
            GLStateManager.glMatrixMode(GL11.GL_MODELVIEW);
            GLStateManager.glPopMatrix();
            GLStateManager.glPopAttrib();
            GLStateManager.glActiveTexture(activeTexture);
            GLStateManager.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawFramebuffer);
            GLStateManager.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFramebuffer);
            GLStateManager.glUseProgram(program);
        }
    }

    private static void drawCentered(Minecraft mc, String text, int width, int y, int color) {
        mc.fontRenderer.drawStringWithShadow(text, (width - mc.fontRenderer.getStringWidth(text)) / 2.0F, y, color);
    }
}
