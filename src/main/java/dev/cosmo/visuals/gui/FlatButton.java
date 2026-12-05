package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** A flat button that is painted by the mod. Click handling comes from the vanilla Button. */
public class FlatButton extends Button {
    private final Supplier<String> label;
    private final BooleanSupplier state;
    private final boolean showState;

    public FlatButton(int x, int y, int w, int h, Supplier<String> label, BooleanSupplier state,
                      boolean showState, Runnable action) {
        super(x, y, w, h, Component.empty(), b -> action.run(), Button.DEFAULT_NARRATION);
        this.label = label;
        this.state = state;
        this.showState = showState;
    }

    public FlatButton(int x, int y, int w, int h, Supplier<String> label, BooleanSupplier state, Runnable action) {
        this(x, y, w, h, label, state, false, action);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = Util.getMillis();
        boolean on = state.getAsBoolean();
        boolean hover = isHovered();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        int accent = Theme.at(now, y * 0.002f);

        int bg = on ? Draw.alpha(accent, hover ? 120 : 85) : (hover ? 0xC02A2A48 : 0xA01C1C30);
        Draw.panel(g, x, y, w, h, bg);
        if (on) g.fill(x, y + 1, x + 2, y + h - 1, accent);

        String s = label.get();
        int ty = y + (h - mc.font.lineHeight) / 2 + 1;
        int color = on ? 0xFFFFFFFF : 0xFFC8C8DC;
        if (w < 30) {
            g.text(mc.font, s, x + (w - mc.font.width(s)) / 2, ty, color, true);
        } else {
            g.text(mc.font, s, x + 7, ty, color, true);
        }
        if (showState) {
            String t = on ? "ON" : "OFF";
            g.text(mc.font, t, x + w - 6 - mc.font.width(t), ty, on ? 0xFF7CFFB0 : 0xFFFF7A7A, true);
        }
    }
}
