package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** Slider for a number setting. Dragging is handled by the vanilla slider. */
public class FlatSlider extends AbstractSliderButton {
    private final Setting.Num setting;

    public FlatSlider(int x, int y, int w, int h, Setting.Num setting) {
        super(x, y, w, h, Component.empty(), setting.normalized());
        this.setting = setting;
    }

    @Override
    protected void updateMessage() {
    }

    @Override
    protected void applyValue() {
        setting.set(setting.min + this.value * (setting.max - setting.min));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = Util.getMillis();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean hover = isHovered();

        Draw.panel(g, x, y, w, h, hover ? 0xC02A2A48 : 0xA01C1C30);
        int fill = (int) (w * Math.max(0.0, Math.min(1.0, setting.normalized())));
        if (fill > 2) Draw.themeBar(g, x, y + 1, fill, h - 2, now, 0.6f, hover ? 150 : 110);

        int ty = y + (h - mc.font.lineHeight) / 2 + 1;
        g.text(mc.font, setting.name, x + 7, ty, 0xFFFFFFFF, true);
        String v = setting.display();
        g.text(mc.font, v, x + w - 6 - mc.font.width(v), ty, 0xFFE6E6FF, true);
    }
}
