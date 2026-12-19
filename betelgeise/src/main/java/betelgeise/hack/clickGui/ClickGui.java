package betelgeise.hack.clickGui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import betelgeise.hack.b;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.Setting;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.settings.impl.MultipleBoolSetting;
import betelgeise.hack.settings.impl.NumberSetting;
import betelgeise.hack.utils.IMinecraft;
import betelgeise.hack.utils.KeyUtil;
import betelgeise.hack.utils.MathUtil;
import betelgeise.hack.utils.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen implements IMinecraft {

    private final List<CategoryButton> categoryButtons = new ArrayList<>();
    private final List<ModuleComponent> moduleComponents = new ArrayList<>();
    private Category currentCategory;

    private final float guiWidth = 350;
    private final float guiHeight = 200;
    private final float sidebarWidth = 35;

    private float scrollOffset = 0f;
    private static final float SCROLL_SPEED = 15f;

    private long openTime = 0;

    public static final Theme[] THEMES = {
        new Theme("Aurora",   new Color(0x667eea), new Color(0x764ba2), new Color(0x667eea), new Color(0x764ba2)),
        new Theme("Sakura",   new Color(0xf093fb), new Color(0xf5576c), new Color(0xf093fb), new Color(0xf5576c)),
        new Theme("Ocean",    new Color(0x4facfe), new Color(0x00f2fe), new Color(0x4facfe), new Color(0x00f2fe)),
        new Theme("Mint",     new Color(0x43e97b), new Color(0x38f9d7), new Color(0x43e97b), new Color(0x38f9d7)),
        new Theme("Sunset",   new Color(0xfa709a), new Color(0xfee140), new Color(0xfa709a), new Color(0xfee140)),
        new Theme("Lavender", new Color(0xa18cd1), new Color(0xfbc2eb), new Color(0xa18cd1), new Color(0xfbc2eb)),
        new Theme("Candy",    new Color(0xfccb90), new Color(0xd57eeb), new Color(0xfccb90), new Color(0xd57eeb)),
        new Theme("Dream",    new Color(0xe0c3fc), new Color(0x8ec5fc), new Color(0xe0c3fc), new Color(0x8ec5fc)),
    };

    public static int currentThemeIndex = 0;

    public static Theme getCurrentTheme() {
        return THEMES[currentThemeIndex];
    }

    public static class Theme {
        public final String name;
        public final Color c1, c2, c3, c4;
        public Theme(String name, Color c1, Color c2, Color c3, Color c4) {
            this.name = name;
            this.c1 = c1; this.c2 = c2; this.c3 = c3; this.c4 = c4;
        }
        public Color[] getRotated(float angle) {
            double rad = Math.toRadians(angle);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            Color tl = interpolate(c1, c2, c3, c4, 0.5f - 0.5f * cos - 0.5f * sin);
            Color bl = interpolate(c1, c2, c3, c4, 0.5f - 0.5f * cos + 0.5f * sin);
            Color br = interpolate(c1, c2, c3, c4, 0.5f + 0.5f * cos + 0.5f * sin);
            Color tr = interpolate(c1, c2, c3, c4, 0.5f + 0.5f * cos - 0.5f * sin);
            return new Color[]{tl, bl, br, tr};
        }
        private Color interpolate(Color a, Color b, Color c, Color d, float t) {
            t = Math.max(0f, Math.min(1f, t));
            float r, g, bl2;
            if (t < 0.333f) {
                float f = t / 0.333f;
                r = a.getRed()   + (b.getRed()   - a.getRed())   * f;
                g = a.getGreen() + (b.getGreen() - a.getGreen()) * f;
                bl2 = a.getBlue()  + (b.getBlue()  - a.getBlue())  * f;
            } else if (t < 0.666f) {
                float f = (t - 0.333f) / 0.333f;
                r = b.getRed()   + (c.getRed()   - b.getRed())   * f;
                g = b.getGreen() + (c.getGreen() - b.getGreen()) * f;
                bl2 = b.getBlue()  + (c.getBlue()  - b.getBlue())  * f;
            } else {
                float f = (t - 0.666f) / 0.334f;
                r = c.getRed()   + (d.getRed()   - c.getRed())   * f;
                g = c.getGreen() + (d.getGreen() - c.getGreen()) * f;
                bl2 = c.getBlue()  + (d.getBlue()  - c.getBlue())  * f;
            }
            return new Color((int) r, (int) g, (int) bl2);
        }
        public Color getAccent() {
            return interpolate(c1, c2, c3, c4, 0.5f);
        }
    }

    public ClickGui() {
        super(Component.empty());
        this.currentCategory = Category.values()[0];
        this.openTime = System.currentTimeMillis();

        float btnY = 0;
        for (Category cat : Category.values()) {
            categoryButtons.add(new CategoryButton(cat, btnY));
            btnY += 30;
        }

        updateModules();
    }

    private void updateModules() {
        moduleComponents.clear();
        scrollOffset = 0f;
        float modY = 0;
        for (Module mod : b.instance.manager.modules) {
            if (mod.category == currentCategory) {
                ModuleComponent comp = new ModuleComponent(mod, modY);
                moduleComponents.add(comp);
                modY += comp.getTotalHeight();
            }
        }
    }

    private void recalcPositions() {
        float modY = 0;
        for (ModuleComponent comp : moduleComponents) {
            comp.relativeY = modY;
            modY += comp.getTotalHeight();
        }
    }

    private float getTotalContentHeight() {
        float h = 0;
        for (ModuleComponent comp : moduleComponents) {
            h += comp.getTotalHeight();
        }
        return h;
    }

    private float getMaxScroll(float visibleHeight) {
        float total = getTotalContentHeight();
        return Math.max(0f, total - visibleHeight);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (currentCategory == Category.THEME) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);

        float x = (this.width - guiWidth) / 2f;
        float y = (this.height - guiHeight) / 2f;

        boolean inPanel = MathUtil.isHover((int) mouseX, (int) mouseY,
            x + sidebarWidth, y + 35, guiWidth - sidebarWidth, guiHeight - 40);

        if (inPanel) {
            float visibleH = guiHeight - 55f;
            scrollOffset -= (float) scrollY * SCROLL_SPEED;
            scrollOffset = Math.max(0f, Math.min(scrollOffset, getMaxScroll(visibleH)));
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);

        float x = (this.width - guiWidth) / 2f;
        float y = (this.height - guiHeight) / 2f;

        RenderUtil.drawBlurredShadow(guiGraphics, x, y, guiWidth, guiHeight, 3, 20, new Color(0, 0, 0, 100));
        RenderUtil.drawRoundedRect(guiGraphics, x, y, guiWidth, guiHeight, 6, new Color(18, 18, 18, 240));

        RenderUtil.drawRoundedRect(guiGraphics, x, y, sidebarWidth, guiHeight, 6, new Color(24, 24, 24, 255));
        RenderUtil.drawRect(guiGraphics, x + sidebarWidth - 4, y + 0.5f, 4, guiHeight - 1, new Color(24, 24, 24, 255));
        RenderUtil.drawRect(guiGraphics, x + sidebarWidth - 1, y, 1, guiHeight, new Color(35, 35, 35, 255));
        b.fontManager.TAHOMA[1].drawString(guiGraphics, "B", x + 10, y + 5, -1, 24f);

        for (CategoryButton btn : categoryButtons) {
            btn.render(guiGraphics, x, y + 20, mouseX, mouseY);
        }

        String title = currentCategory.name();
        b.fontManager.SFUI[1].drawString(guiGraphics, title, x + sidebarWidth + 20, y + 20, new Color(220, 220, 220).getRGB(), 24f);
        RenderUtil.drawRect(guiGraphics, x + sidebarWidth + 20, y + 30, guiWidth - sidebarWidth - 40, 1, new Color(35, 35, 35, 255));

        if (currentCategory == Category.THEME) {
            float elapsed = (System.currentTimeMillis() - openTime) / 1000f;
            float angle = (elapsed * 60f) % 360f;
            renderThemeButtons(guiGraphics, x + sidebarWidth + 20, y + 50, mouseX, mouseY, angle);
        } else {
            int scissorX = (int)(x + sidebarWidth);
            int scissorY = (int)(y + 35);
            int scissorX2 = (int)(x + guiWidth);
            int scissorY2 = (int)(y + guiHeight - 5);

            guiGraphics.enableScissor(scissorX, scissorY, scissorX2, scissorY2);
            for (ModuleComponent mod : moduleComponents) {
                mod.render(guiGraphics, x + sidebarWidth + 20, y + 50 - scrollOffset, mouseX, mouseY);
            }
            guiGraphics.disableScissor();

            float visibleH = guiHeight - 55f;
            float maxScroll = getMaxScroll(visibleH);
            if (maxScroll > 0) {
                float trackH = guiHeight - 45f;
                float thumbH = Math.max(20f, trackH * (visibleH / getTotalContentHeight()));
                float thumbY = (scrollOffset / maxScroll) * (trackH - thumbH);
                float trackX = x + guiWidth - 5f;
                RenderUtil.drawRoundedRect(guiGraphics, trackX, y + 38, 3f, trackH, 1.5f, new Color(30, 30, 30, 180));
                RenderUtil.drawRoundedRect(guiGraphics, trackX, y + 38 + thumbY, 3f, thumbH, 1.5f, new Color(70, 70, 70, 200));
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    private void renderThemeButtons(GuiGraphics guiGraphics, float startX, float startY, int mouseX, int mouseY, float angle) {
        float btnW = 66f;
        float btnH = 26f;
        float gap = 8f;
        float cols = 4f;

        for (int i = 0; i < THEMES.length; i++) {
            Theme theme = THEMES[i];
            int col = i % (int) cols;
            int row = i / (int) cols;
            float bx = startX + col * (btnW + gap);
            float by = startY + row * (btnH + gap);

            float themeAngle = (angle + i * 45f) % 360f;
            Color[] rotated = theme.getRotated(themeAngle);

            boolean hovered = MathUtil.isHover(mouseX, mouseY, bx, by, btnW, btnH);
            boolean active = currentThemeIndex == i;

            RenderUtil.drawRoundedGradientRect(guiGraphics, bx, by, btnW, btnH, 5f,
                rotated[0], rotated[1], rotated[2], rotated[3]);

            if (active) {
                RenderUtil.drawRoundedRect(guiGraphics, bx - 1, by - 1, btnW + 2, btnH + 2, 6f,
                    new Color(255, 255, 255, 60));
            }
            if (hovered && !active) {
                RenderUtil.drawRoundedRect(guiGraphics, bx, by, btnW, btnH, 5f,
                    new Color(255, 255, 255, 20));
            }

            float nameWidth = b.fontManager.SFUI[0].getStringWidth(theme.name);
            b.fontManager.SFUI[0].drawString(guiGraphics, theme.name,
                bx + btnW / 2f - nameWidth / 2f, by + 9f, new Color(255, 255, 255, 220).getRGB());
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {}

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float x = (this.width - guiWidth) / 2f;
        float y = (this.height - guiHeight) / 2f;

        for (CategoryButton btn : categoryButtons) {
            if (btn.click((int) mouseX, (int) mouseY, (int) button, x, y + 20)) {
                if (currentCategory != btn.category) {
                    currentCategory = btn.category;
                    updateModules();
                }
                return true;
            }
        }

        if (currentCategory == Category.THEME) {
            float startX = x + sidebarWidth + 20;
            float startY = y + 50;
            float btnW = 66f;
            float btnH = 26f;
            float gap = 8f;
            for (int i = 0; i < THEMES.length; i++) {
                int col = i % 4;
                int row = i / 4;
                float bx = startX + col * (btnW + gap);
                float by = startY + row * (btnH + gap);
                if (button == 0 && MathUtil.isHover((int) mouseX, (int) mouseY, bx, by, btnW, btnH)) {
                    currentThemeIndex = i;
                    return true;
                }
            }
        } else {
            for (ModuleComponent mod : moduleComponents) {
                if (mod.click((int) mouseX, (int) mouseY, (int) button, x + sidebarWidth + 20, y + 50 - scrollOffset)) {
                    recalcPositions();
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        float x = (this.width - guiWidth) / 2f;
        float y = (this.height - guiHeight) / 2f;
        for (ModuleComponent mod : moduleComponents) {
            mod.drag((int) mouseX, x + sidebarWidth + 20, y + 50 - scrollOffset);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (ModuleComponent mod : moduleComponents) {
            mod.releaseSlider();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (ModuleComponent mod : moduleComponents) {
            mod.key(keyCode);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static class CategoryButton {
        public final Category category;
        public final float relativeY;

        public CategoryButton(Category category, float relativeY) {
            this.category = category;
            this.relativeY = relativeY;
        }

        public void render(GuiGraphics guiGraphics, float guiX, float startY, int mouseX, int mouseY) {
            float rx = guiX;
            float ry = startY + relativeY;
            float rw = 25;
            float rh = 25;

            boolean hovered = MathUtil.isHover(mouseX, mouseY, rx, ry, rw, rh);
            ClickGui screen = (ClickGui) mc.screen;
            boolean active = screen != null && screen.currentCategory == this.category;

            Color bgColor = active ? new Color(40, 40, 40, 255) : (hovered ? new Color(30, 30, 30, 180) : new Color(0, 0, 0, 0));
            int textColor = active ? -1 : (hovered ? new Color(200, 200, 200).getRGB() : new Color(140, 140, 140).getRGB());

            if (bgColor.getAlpha() > 0) {
                RenderUtil.drawRoundedRect(guiGraphics, rx, ry, rw, rh, 10, bgColor);
            }

            if (active) {
                RenderUtil.drawRoundedRect(guiGraphics, rx, ry + 5, 3, 14, 1.5f, new Color(0, 150, 255, 255));
            }
        }

        public boolean click(int mouseX, int mouseY, int button, float guiX, float startY) {
            float rx = guiX + 8;
            float ry = startY + relativeY;
            return button == 0 && MathUtil.isHover(mouseX, mouseY, rx, ry, 104, 26);
        }
    }

    private static class ModuleComponent {
        public final Module module;
        public float relativeY;
        private boolean binding = false;
        private boolean expanded = false;
        private NumberSetting draggingSlider = null;

        private static final float MODULE_H = 26f;
        private static final float SETTING_H = 22f;
        private static final float RW = 290f;

        public ModuleComponent(Module module, float relativeY) {
            this.module = module;
            this.relativeY = relativeY;
        }

        public float getTotalHeight() {
            float h = MODULE_H + 4f;
            if (!expanded || module.settings == null || module.settings.isEmpty()) return h;
            for (Setting s : module.settings) {
                if (s.shouldBeShownTenacityClickgui()) continue;
                h += s instanceof MultipleBoolSetting mbs
                    ? SETTING_H + mbs.getBoolSettings().size() * SETTING_H
                    : SETTING_H;
            }
            h += 4f;
            return h;
        }

        public void render(GuiGraphics guiGraphics, float startX, float startY, int mouseX, int mouseY) {
            float rx = startX;
            float ry = startY + relativeY;

            Theme theme = ClickGui.getCurrentTheme();
            Color accent = theme.getAccent();

            boolean hovered = MathUtil.isHover(mouseX, mouseY, rx, ry, RW, MODULE_H);
            Color panelColor = module.enable ? new Color(30, 30, 30, 255) : new Color(24, 24, 24, 255);

            boolean hasSettings = module.settings != null && !module.settings.isEmpty();
            if (expanded && hasSettings) {
                float totalH = getTotalHeight() - 4f;
                RenderUtil.drawRoundedRect(guiGraphics, rx, ry, RW, totalH, 5, new Color(20, 20, 20, 255));
            }

            RenderUtil.drawRoundedRect(guiGraphics, rx, ry, RW, MODULE_H, 5, panelColor);

            if (hovered) {
                RenderUtil.drawRoundedRect(guiGraphics, rx, ry, RW, MODULE_H, 5, new Color(255, 255, 255, 8));
            }

            int nameColor = module.enable ? accent.getRGB() : new Color(200, 200, 200).getRGB();
            b.fontManager.SFUI[0].drawString(guiGraphics, module.name, rx + 10, ry + 9, nameColor);

            String keyText = binding ? "..." : (module.key == 0 ? "bind" : KeyUtil.getKey(module.key).toUpperCase());
            float keyWidth = b.fontManager.SFUI[0].getStringWidth(keyText);
            Color keyBg = binding ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40) : new Color(35, 35, 35, 255);
            int keyColor = binding ? accent.getRGB() : new Color(130, 130, 130).getRGB();
            float keyOff = hasSettings ? 18f : 0f;
            RenderUtil.drawRoundedRect(guiGraphics, rx + RW - 15 - keyWidth - keyOff, ry + 6, keyWidth + 8, 14, 4, keyBg);
            b.fontManager.SFUI[0].drawString(guiGraphics, keyText, rx + RW - 11 - keyWidth - keyOff, ry + 9, keyColor);

            if (hasSettings) {
                String arrow = expanded ? "^" : "v";
                float aw = b.fontManager.SFUI[0].getStringWidth(arrow);
                b.fontManager.SFUI[0].drawString(guiGraphics, arrow, rx + RW - aw - 5, ry + 9, new Color(70, 70, 70).getRGB());
            }

            if (expanded && hasSettings) {
                float sy = ry + MODULE_H + 2f;
                for (Setting s : module.settings) {
                    if (s.shouldBeShownTenacityClickgui()) continue;
                    sy = renderSetting(guiGraphics, s, rx + 8, sy, RW - 16, mouseX, mouseY, accent, theme);
                }
            }
        }

        private float renderSetting(GuiGraphics g, Setting s, float sx, float sy, float sw, int mx, int my, Color accent, Theme theme) {
            if (s instanceof BooleanSetting bs) {
                boolean on = bs.isEnabled();
                if (MathUtil.isHover(mx, my, sx, sy, sw, SETTING_H))
                    RenderUtil.drawRoundedRect(g, sx, sy, sw, SETTING_H, 4, new Color(255, 255, 255, 4));
                b.fontManager.SFUI[0].drawString(g, bs.name, sx + 4, sy + 5, new Color(160, 160, 160).getRGB());
                float tx = sx + sw - 24f, ty = sy + 5f;
                RenderUtil.drawRoundedRect(g, tx, ty, 20f, 11f, 5.5f,
                    on ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 100) : new Color(40, 40, 40, 255));
                RenderUtil.drawRoundedRect(g, on ? tx + 10f : tx + 1f, ty + 1f, 9f, 9f, 4.5f,
                    on ? accent : new Color(100, 100, 100));
                return sy + SETTING_H;

            } else if (s instanceof NumberSetting ns) {
                b.fontManager.SFUI[0].drawString(g, ns.name, sx + 4, sy + 4, new Color(160, 160, 160).getRGB());
                String val = formatDouble(ns.getValue());
                float vw = b.fontManager.SFUI[0].getStringWidth(val);
                b.fontManager.SFUI[0].drawString(g, val, sx + sw - vw - 4, sy + 4, accent.getRGB());
                float ty = sy + SETTING_H - 6f;
                float tw = sw - 8f;
                RenderUtil.drawRoundedRect(g, sx + 4, ty, tw, 3f, 1.5f, new Color(38, 38, 38, 255));
                float pct = (float)((ns.getValue() - ns.getMinValue()) / (ns.getMaxValue() - ns.getMinValue()));
                pct = Math.max(0f, Math.min(1f, pct));
                if (pct > 0f) {
                    Color[] rot = theme.getRotated(45f);
                    RenderUtil.drawRoundedGradientRect(g, sx + 4, ty, tw * pct, 3f, 1.5f, rot[0], rot[1], rot[2], rot[3]);
                }
                RenderUtil.drawRoundedRect(g, sx + 4 + tw * pct - 4f, ty - 2.5f, 8f, 8f, 4f, accent);
                return sy + SETTING_H;

            } else if (s instanceof ModeSetting ms) {
                if (MathUtil.isHover(mx, my, sx, sy, sw, SETTING_H))
                    RenderUtil.drawRoundedRect(g, sx, sy, sw, SETTING_H, 4, new Color(255, 255, 255, 4));
                b.fontManager.SFUI[0].drawString(g, ms.name, sx + 4, sy + 5, new Color(160, 160, 160).getRGB());
                String mode = ms.getMode();
                float mw = b.fontManager.SFUI[0].getStringWidth(mode);
                RenderUtil.drawRoundedRect(g, sx + sw - mw - 12, sy + 4, mw + 8, 13, 4, new Color(33, 33, 33, 255));
                b.fontManager.SFUI[0].drawString(g, mode, sx + sw - mw - 8, sy + 5, accent.getRGB());
                return sy + SETTING_H;

            } else if (s instanceof MultipleBoolSetting mbs) {
                b.fontManager.SFUI[0].drawString(g, mbs.name, sx + 4, sy + 5, new Color(120, 120, 120).getRGB());
                float subY = sy + SETTING_H;
                for (BooleanSetting sub : mbs.getBoolSettings()) {
                    boolean on = sub.isEnabled();
                    if (MathUtil.isHover(mx, my, sx + 6, subY, sw - 6, SETTING_H))
                        RenderUtil.drawRoundedRect(g, sx + 6, subY, sw - 6, SETTING_H, 4, new Color(255, 255, 255, 4));
                    b.fontManager.SFUI[0].drawString(g, sub.name, sx + 10, subY + 5, new Color(140, 140, 140).getRGB());
                    float tx = sx + sw - 24f, ty = subY + 5f;
                    RenderUtil.drawRoundedRect(g, tx, ty, 20f, 11f, 5.5f,
                        on ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 100) : new Color(40, 40, 40, 255));
                    RenderUtil.drawRoundedRect(g, on ? tx + 10f : tx + 1f, ty + 1f, 9f, 9f, 4.5f,
                        on ? accent : new Color(100, 100, 100));
                    subY += SETTING_H;
                }
                return subY;
            }

            return sy + SETTING_H;
        }

        private String formatDouble(double v) {
            if (v == Math.floor(v)) return String.valueOf((int) v);
            return String.format("%.2f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
        }

        public boolean click(int mouseX, int mouseY, int button, float startX, float startY) {
            float rx = startX;
            float ry = startY + relativeY;
            boolean hasSettings = module.settings != null && !module.settings.isEmpty();

            if (MathUtil.isHover(mouseX, mouseY, rx, ry, RW, MODULE_H)) {
                if (button == 0) {
                    if (hasSettings && mouseX > rx + RW - 16) {
                        expanded = !expanded;
                        return true;
                    }
                    module.toggle();
                    return true;
                } else if (button == 1) {
                    if (hasSettings) {
                        expanded = !expanded;
                        return true;
                    }
                } else if (button == 2) {
                    binding = !binding;
                    return true;
                }
            }

            if (expanded && hasSettings) {
                float sy = ry + MODULE_H + 2f;
                for (Setting s : module.settings) {
                    if (s.shouldBeShownTenacityClickgui()) continue;
                    float sx = rx + 8, sw = RW - 16;

                    if (s instanceof BooleanSetting bs) {
                        if (button == 0 && MathUtil.isHover(mouseX, mouseY, sx, sy, sw, SETTING_H)) {
                            bs.toggle(); return true;
                        }
                    } else if (s instanceof NumberSetting ns) {
                        float ty = sy + SETTING_H - 6f, tw = sw - 8f;
                        if (button == 0 && MathUtil.isHover(mouseX, mouseY, sx + 4, ty - 3, tw, 9)) {
                            float pct = Math.max(0f, Math.min(1f, (mouseX - (sx + 4)) / tw));
                            ns.setValue(ns.getMinValue() + pct * (ns.getMaxValue() - ns.getMinValue()));
                            draggingSlider = ns;
                            return true;
                        }
                    } else if (s instanceof ModeSetting ms) {
                        if (MathUtil.isHover(mouseX, mouseY, sx, sy, sw, SETTING_H)) {
                            if (button == 0) ms.cycleForwards();
                            else if (button == 1) ms.cycleBackwards();
                            return true;
                        }
                    } else if (s instanceof MultipleBoolSetting mbs) {
                        float subY = sy + SETTING_H;
                        for (BooleanSetting sub : mbs.getBoolSettings()) {
                            if (button == 0 && MathUtil.isHover(mouseX, mouseY, sx + 6, subY, sw - 6, SETTING_H)) {
                                sub.toggle(); return true;
                            }
                            subY += SETTING_H;
                        }
                    }

                    sy += s instanceof MultipleBoolSetting mbs2
                        ? SETTING_H + mbs2.getBoolSettings().size() * SETTING_H
                        : SETTING_H;
                }
            }

            return false;
        }

        public void drag(int mouseX, float startX, float startY) {
            if (draggingSlider == null) return;
            float rx = startX;
            float tw = RW - 16 - 8f;
            float pct = Math.max(0f, Math.min(1f, (mouseX - (rx + 8 + 4)) / tw));
            draggingSlider.setValue(draggingSlider.getMinValue() + pct * (draggingSlider.getMaxValue() - draggingSlider.getMinValue()));
        }

        public void releaseSlider() {
            draggingSlider = null;
        }

        public void key(int key) {
            if (binding) {
                module.key = (key == 256) ? 0 : key;
                binding = false;
                return;
            }
        }
    }
}