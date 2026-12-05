package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** The background of the menu: dark panel, animated header, column dividers. Never clickable. */
public class PanelWidget extends AbstractWidget {
    public PanelWidget(int x, int y, int w, int h) {
        super(x, y, w, h, Component.empty());
        this.active = false;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = Util.getMillis();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        Draw.panel(g, x, y, w, h, 0xE60E0E18);
        g.fill(x + 1, y, x + w - 1, y + 24, 0xF01A1A32);
        Draw.themeBar(g, x + 1, y + 24, w - 2, 1, now, 1.0f, 255);
        Draw.outline(g, x, y, w, h, Draw.alpha(Theme.at(now, 0.0f), 110));

        Draw.gradientText(g, mc.font, "COSMO VISUALS", x + 10, y + 8, now, 0.8f, 255);
        String hint = "Right Shift closes";
        g.text(mc.font, hint, x + w - 10 - mc.font.width(hint), y + 8, 0xFF8C8CA8, true);

        // column dividers
        g.fill(x + 94, y + 30, x + 95, y + h - 8, 0x30FFFFFF);
        g.fill(x + 236, y + 30, x + 237, y + h - 8, 0x30FFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
