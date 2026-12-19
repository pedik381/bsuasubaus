package betelgeise.hack.module.modules;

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
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.CommonComponents;
import java.awt.Color;
import java.util.Collection;

public class Potions extends Module {

    public final DragUtil drag = new DragUtil(250, 100, 100, 22.5f);
    
    private float width, height;
    private float a;

    public Potions() {
        super("Potions", Category.VISUAL);
    }

    @Subscribe
    public void onRender2d(EventRender2D e) {
        if (mc.player == null) return;

        Collection<MobEffectInstance> effects = mc.player.getActiveEffects();
        boolean hasEffects = !effects.isEmpty();
        
        if (mc.screen instanceof ChatScreen) {
        	a = 1.0f;
        } else {
        a = MathUtil.lerp(a, hasEffects ? 1.0f : 0.0f, 10);
        }

        if (a <= 0.01f) {
            drag.height = 22.5f;
            return;
        }

        float speed = 16.0f; 
        float angle = (System.currentTimeMillis() % (int)(360 * speed)) / speed;
        Color[] themeColors = ClickGui.getCurrentTheme().getRotated(angle);
        
        Color[] colors = new Color[4];
        for (int i = 0; i < 4; i++) {
            colors[i] = new Color(themeColors[i].getRed(), themeColors[i].getGreen(), themeColors[i].getBlue(), (int) (themeColors[i].getAlpha() * a));
        }
        PostProcessing p = (PostProcessing) b.instance.manager.getModule(PostProcessing.class);
        GuiGraphics guiGraphics = e.getGuiGraphics();

        width = MathUtil.lerp(width, 100, 10);
        height = MathUtil.lerp(height, drag.height, 10);

        float h = 22.5f;
        float yy = 0;
        
        if(p.Blur.isEnabled()) {
        BlurUtil.drawBlur(drag.x, drag.y + 3, width, height - 5, p.br.getValue().floatValue() * a);
        }
        StencilUtil.initStencilToWrite();
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 0.5f, drag.y + 0.5f, width - 1, height - 1, 4, new Color(24, 24, 24, (int) (255 * a)));
        StencilUtil.readStencilBuffer(0);
        
        if(p.Glow.isEnabled()) {
        GlowUtil.drawGlowGradient2(guiGraphics, drag.x - 2.5f, drag.y + 0.5f, width + 5, height - 1, p.gr.getValue().intValue(), colors[0], colors[1], colors[2], colors[3]);
        }
        RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x - 2.5f, drag.y + 0.5f, width + 5, height - 1, 5, colors[0], colors[1], colors[2], colors[3]);
        
        StencilUtil.readStencilBuffer(1);
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y, width, height, 4, new Color(255, 255, 255, (int) (30 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y, width, 22, 1.5f, new Color(0, 0, 0, (int) (255 * a)));
        
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 5.5f, drag.y + 9, 16, 8, 2, new Color(255,255,255, (int) (255 * a)));
        RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x + 6.5f, drag.y + 10, 14, 6, 1, colors[0], colors[1], colors[2], colors[3]);
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 9.5f, drag.y + 7, 8, 3.25f, 0, new Color(255,255,255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 8.5f, drag.y + 5, 10, 3.25f, 0, new Color(255,255,255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y + height - 3, width, 10, 2, new Color(0, 0, 0, (int) (255 * a)));
        
        String title = "POTIONS";
        b.fontManager.BENZIN[2].drawString(guiGraphics, title, drag.x + 25.5f, drag.y + 3, new Color(255, 255, 255, (int) (255 * a)).getRGB(), 10f);

        for (MobEffectInstance effect : effects) {
            int alphaValue = (int) (255 * a);
            alphaValue = Math.max(0, Math.min(255, alphaValue));

            MutableComponent nameComp = effect.getEffect().value().getDisplayName().copy();
            if (effect.getAmplifier() >= 1 && effect.getAmplifier() <= 9) {
                nameComp.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + (effect.getAmplifier() + 1)));
            }
            String effectName = nameComp.getString();

            b.fontManager.BENZIN[2].drawString(guiGraphics, effectName, drag.x + 6, drag.y + 22.5f + yy, new Color(255, 255, 255, alphaValue).getRGB(), 7f);

            String durationText = MobEffectUtil.formatDuration(effect, 1.0F, mc.level.tickRateManager().tickrate()).getString();
            float wDuration = b.fontManager.BENZIN[2].getStringWidth(durationText, 8f);
            b.fontManager.BENZIN[2].drawString(guiGraphics, durationText, drag.x + width + 1 - wDuration, drag.y + 23.5f + yy, new Color(200, 200, 200, alphaValue).getRGB(), 6f);

            h += 14;
            yy += 14;
        }

        StencilUtil.uninitStencilBuffer();

        drag.width = width;
        drag.height = h;
    }
}