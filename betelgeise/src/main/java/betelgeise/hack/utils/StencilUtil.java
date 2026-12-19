package betelgeise.hack.utils;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;

public class StencilUtil {

    static Minecraft mc = Minecraft.getInstance();

    public static void checkSetupFBO(RenderTarget renderTarget) {
        if (renderTarget != null) {
            if (renderTarget.depthBufferId > -1) {
                setupFBO(renderTarget);
                renderTarget.depthBufferId = -1;
            }
        }
    }

    public static void setupFBO(RenderTarget renderTarget) {
        glDeleteRenderbuffers(renderTarget.depthBufferId);
        final int stencilDepthBufferID = glGenRenderbuffers();
        glBindRenderbuffer(GL_RENDERBUFFER, stencilDepthBufferID);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH24_STENCIL8,
                mc.getWindow().getWidth(), mc.getWindow().getHeight());
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_STENCIL_ATTACHMENT, GL_RENDERBUFFER, stencilDepthBufferID);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, stencilDepthBufferID);
    }

    public static void initStencilToWrite() {
        mc.getMainRenderTarget().bindWrite(false);
        checkSetupFBO(mc.getMainRenderTarget());
        glClear(GL_STENCIL_BUFFER_BIT);
        glEnable(GL_STENCIL_TEST);
        glStencilFunc(GL_ALWAYS, 1, 1);
        glStencilOp(GL_REPLACE, GL_REPLACE, GL_REPLACE);
        glColorMask(false, false, false, false);
    }

    public static void readStencilBuffer(int ref) {
        glColorMask(true, true, true, true);
        glStencilFunc(GL_EQUAL, ref, 1);
        glStencilOp(GL_KEEP, GL_KEEP, GL_KEEP);
    }

    public static void uninitStencilBuffer() {
        glDisable(GL_STENCIL_TEST);
    }
}