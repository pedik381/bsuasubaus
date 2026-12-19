package betelgeise.hack.utils;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public class BlurUtil implements IMinecraft {

    private static final ResourceLocation BLUR_ID = ResourceLocation.withDefaultNamespace("blur");
    private static final float DOWNSAMPLE = 0.25f;

    private static RenderTarget blurBuffer = null;
    private static RenderTarget resultBuffer = null;
    private static int cachedW = -1, cachedH = -1;

    private static void ensureBuffers() {
        int w = mc.getWindow().getWidth();
        int h = mc.getWindow().getHeight();
        if (blurBuffer == null || cachedW != w || cachedH != h) {
            if (blurBuffer != null) blurBuffer.destroyBuffers();
            if (resultBuffer != null) resultBuffer.destroyBuffers();
            int bw = Math.max(1, (int)(w * DOWNSAMPLE));
            int bh = Math.max(1, (int)(h * DOWNSAMPLE));
            blurBuffer = new TextureTarget(bw, bh, false);
            resultBuffer = new TextureTarget(w, h, false);
            cachedW = w;
            cachedH = h;
        }
    }

    public static void drawBlur(float x, float y, float width, float height, float radius) {
        PostChain postchain = mc.getShaderManager().getPostChain(BLUR_ID, LevelTargetBundle.MAIN_TARGETS);
        if (postchain == null) return;

        ensureBuffers();

        double scale = mc.getWindow().getGuiScale();
        int screenW = mc.getWindow().getWidth();
        int screenH = mc.getWindow().getHeight();

        int px = (int) Math.round(x * scale);
        int py = (int) Math.round((mc.getWindow().getGuiScaledHeight() - y - height) * scale);
        int pw = (int) Math.round(width * scale);
        int ph = (int) Math.round(height * scale);

        int pad = (int) Math.ceil(radius * scale * 1.5);
        int bx = Math.max(px - pad, 0);
        int by = Math.max(py - pad, 0);
        int bw = Math.min(pw + pad * 2, screenW - bx);
        int bh = Math.min(ph + pad * 2, screenH - by);

        int sx = (int) Math.round(bx * DOWNSAMPLE);
        int sy = (int) Math.round(by * DOWNSAMPLE);
        int sw = (int) Math.round(bw * DOWNSAMPLE);
        int sh = (int) Math.round(bh * DOWNSAMPLE);

        int rpx = (int) Math.round(px * DOWNSAMPLE);
        int rpy = (int) Math.round(py * DOWNSAMPLE);
        int rpw = (int) Math.round(pw * DOWNSAMPLE);
        int rph = (int) Math.round(ph * DOWNSAMPLE);

        boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (scissorWasEnabled) GL11.glDisable(GL11.GL_SCISSOR_TEST);

        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, mc.getMainRenderTarget().frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, blurBuffer.frameBufferId);
        GL30.glBlitFramebuffer(bx, by, bx + bw, by + bh, sx, sy, sx + sw, sy + sh, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_LINEAR);

        postchain.setUniform("Radius", radius * DOWNSAMPLE);
        postchain.process(blurBuffer, mc.gameRenderer.resourcePool);

        GL11.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, blurBuffer.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, resultBuffer.frameBufferId);
        GL30.glBlitFramebuffer(rpx, rpy, rpx + rpw, rpy + rph, px, py, px + pw, py + ph, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_LINEAR);

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, resultBuffer.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, mc.getMainRenderTarget().frameBufferId);

        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(px, py, pw, ph);
        GL30.glBlitFramebuffer(px, py, px + pw, py + ph, px, py, px + pw, py + ph, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_LINEAR);

        if (scissorWasEnabled) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
        } else {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }

        mc.getMainRenderTarget().bindWrite(false);
    }
}