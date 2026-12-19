package betelgeise.hack.module.modules;

import java.awt.Color;
import com.google.common.eventbus.Subscribe;

import betelgeise.hack.b;
import betelgeise.hack.clickGui.ClickGui;
import betelgeise.hack.event.EventRender2D;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.BlurUtil;
import betelgeise.hack.utils.DragUtil;
import betelgeise.hack.utils.GlowUtil;
import betelgeise.hack.utils.MathUtil;
import betelgeise.hack.utils.RenderUtil;
import betelgeise.hack.utils.StencilUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.AbstractClientPlayer;

public class TargetHud extends Module {
    public final DragUtil drag = new DragUtil(300, 300, 160, 50);
    private final Minecraft mc = Minecraft.getInstance();
    private LivingEntity t = null;
    private long lHitTime = 0;
    private float a = 0.0f;

    public TargetHud() {
        super("Target Hud", Category.VISUAL);
    }
    
    @Subscribe
    public void onRender2D(EventRender2D e) {
        if (mc.player == null) {
            t = null;
            a = 0.0f;
            return;
        }
        
        if (mc.screen instanceof ChatScreen) {
            t = mc.player;
            lHitTime = System.currentTimeMillis();
        } else {
            if (mc.hitResult instanceof EntityHitResult entityHit && mc.player.swinging) {
                if (entityHit.getEntity() instanceof LivingEntity living) {
                    t = living;
                    lHitTime = System.currentTimeMillis();
                }
            }
            
            if (t != null && t != mc.player) {
                if (!t.isAlive() || mc.player.distanceTo(t) > 20.0F || (System.currentTimeMillis() - lHitTime > 3000)) {
                    t = null;
                }
            } else if (t == mc.player) {
                t = null;
            }
        }
        
        boolean hasTarget = t != null;
        a = MathUtil.lerp(a, hasTarget ? 1.0f : 0.0f, 10);
        
        if (a <= 0.01f) return;
        
        float speed = 16.0f; 
        float angle = (System.currentTimeMillis() % (int)(360 * speed)) / speed;
        Color[] themeColors = ClickGui.getCurrentTheme().getRotated(angle);
        
        Color[] colors = new Color[4];
        for (int i = 0; i < 4; i++) {
            colors[i] = new Color(themeColors[i].getRed(), themeColors[i].getGreen(), themeColors[i].getBlue(), (int) (themeColors[i].getAlpha() * a));
        }
        
        GuiGraphics guiGraphics = e.getGuiGraphics();
        PostProcessing p = (PostProcessing) b.instance.manager.getModule(PostProcessing.class);
        
        if (p.Blur.isEnabled()) {
            BlurUtil.drawBlur(drag.x, drag.y, 160, 50, p.br.getValue().floatValue() * a);
        }
        
        if (p.Glow.isEnabled()) {
            StencilUtil.initStencilToWrite();
            RenderUtil.drawRoundedRect(guiGraphics, drag.x + 0.5f, drag.y + 0.5f, 160 - 1, 50 - 1.5f, 6, new Color(255, 255, 255, (int) (30 * a)));
            StencilUtil.readStencilBuffer(0);
            GlowUtil.drawGlowGradient2(guiGraphics, drag.x, drag.y, 160, 50, p.gr.getValue().intValue(), colors[0], colors[1], colors[2], colors[3]);
            StencilUtil.uninitStencilBuffer();
        }
        StencilUtil.initStencilToWrite();
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 0.5f, drag.y, 160 - 1, 50, 6, new Color(255, 255, 255, (int) (30 * a)));
        StencilUtil.readStencilBuffer(0);
        RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x - 3, drag.y + 0.25f, 166, 49, 6, colors[0], colors[1], colors[2], colors[3]);
        StencilUtil.uninitStencilBuffer();
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y, 160, 50, 6, new Color(255, 255, 255, (int) (30 * a)));
        
        LivingEntity entityToRender = t != null ? t : mc.player;
        if (entityToRender == null) return;
        
        b.fontManager.BENZIN[2].drawString(guiGraphics, entityToRender.getName().getString(), drag.x + 52, drag.y + 4, t.hurtTime > 0 ? new Color(255, 0, 0, (int) (255 * a)).getRGB() : new Color(255, 255, 255, (int) (255 * a)).getRGB(), 12f);
        b.fontManager.BENZIN[2].drawString(guiGraphics, String.format("HP: %.1f", + entityToRender.getHealth() / 2), drag.x + 53.5f, drag.y + 30, t.hurtTime > 0 ? new Color(255, 0, 0, (int) (255 * a)).getRGB() : new Color(255, 255, 255, (int) (255 * a)).getRGB(), 6f);
        b.fontManager.BENZIN[2].drawString(guiGraphics, String.format("distance: %.1f", mc.player.distanceTo(entityToRender)), drag.x + 100, drag.y + 30, t.hurtTime > 0 ? new Color(255, 0, 0, (int) (255 * a)).getRGB() : new Color(255, 255, 255, (int) (255 * a)).getRGB(), 6f);
        
        if (entityToRender instanceof net.minecraft.world.entity.player.Player playerTarget) {
            if (p.Glow.isEnabled()) {
            GlowUtil.drawGlowGradient2(guiGraphics, drag.x + 5, drag.y + 5.5f, 39, 39.5f, 10, colors[0], colors[1], colors[2], colors[3]);
            }
            RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x + 5, drag.y + 5.5f, 40, 39.5f, 6, colors[0], colors[1], colors[2], colors[3]);
            RenderUtil.dh(guiGraphics, (AbstractClientPlayer) playerTarget, drag.x + 7, drag.y + 7, 36, 36, 4, t.hurtTime > 0 ? new Color(255, 0, 0, (int) (255 * a)) : new Color(255, 255, 255, (int) (255 * a)));
        } else {
            RenderUtil.drawRoundedRect(guiGraphics, drag.x + 5, drag.y + 5, 40, 40, 4, new Color(255, 255, 255, (int) (50 * a)));
        }
        
        float hpProgress = Math.max(0.0F, Math.min(1.0F, entityToRender.getHealth() / entityToRender.getMaxHealth()));
        float barWidth = 100 * hpProgress;
        
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 52, drag.y + 22, 100, 8, 2.5f, new Color(0, 0, 0, (int) (255 * a)));
        
        if (barWidth > 0) {
            RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x + 52, drag.y + 22, (int) barWidth, 8, 2, colors[0], colors[1], colors[2], colors[3]);
            if (p.Glow.isEnabled()) {
            GlowUtil.drawGlowGradient2(guiGraphics, drag.x + 52, drag.y + 22, (int) barWidth, 8, 9, colors[0], colors[1], colors[2], colors[3]);
            }
        }
    }
}