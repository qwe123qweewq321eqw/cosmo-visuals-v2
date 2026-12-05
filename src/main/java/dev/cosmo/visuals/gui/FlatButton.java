package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Theme;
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
    public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        boolean on = state.getAsBoolean();
        boolean hover = isHovered();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        int accent = Theme.at(now, y * 0.002f);

        // fully opaque: the vanilla button sprite is drawn first and must be covered
        int base = hover ? 0xFF2A2A48 : 0xFF1C1C30;
        int bg = on ? Theme.lerp(base, accent, hover ? 0.45f : 0.33f) : base;
        g.fill(x, y, x + w, y + h, bg);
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
