package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * The settings menu: categories on the left, modules in the middle, options on the right.
 * Every widget is a flat custom-painted vanilla widget, so clicks and dragging just work.
 */
public class ClickGui extends Screen {
    private static Module.Category lastCategory = Module.Category.COMBAT;
    private static Module lastSelected;

    private final Screen parent;
    private Module.Category category = lastCategory;
    private Module selected = lastSelected;
    private int modulePage, settingPage;

    private int px, py, pw, ph;

    public ClickGui(Screen parent) {
        super(Component.literal("Cosmo Visuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<Module> mods = ModuleManager.of(category);
        if (selected == null || selected.category != category) {
            selected = mods.isEmpty() ? null : mods.get(0);
            lastSelected = selected;
        }

        pw = Math.min(this.width - 16, 480);
        ph = Math.min(this.height - 16, 290);
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;

        this.addRenderableWidget(new PanelWidget(px, py, pw, ph));

        // ---------------------------------------------------------- categories
        int ty = py + 34;
        for (Module.Category c : Module.Category.values()) {
            final Module.Category cc = c;
            this.addRenderableWidget(new FlatButton(px + 8, ty, 80, 20, () -> cc.label, () -> cc == category, () -> {
                category = cc;
                lastCategory = cc;
                selected = null;
                modulePage = 0;
                settingPage = 0;
                this.rebuildWidgets();
            }));
            ty += 23;
        }

        // ---------------------------------------------------------- modules
        int mx = px + 100, mw = 132, my = py + 34;
        int rowH = 22;
        int rows = Math.max(3, (ph - 34 - 34) / rowH);
        int maxPage = Math.max(0, (mods.size() - 1) / rows);
        modulePage = Math.min(modulePage, maxPage);
        int from = modulePage * rows;
        int to = Math.min(mods.size(), from + rows);
        for (int i = from; i < to; i++) {
            final Module m = mods.get(i);
            int yy = my + (i - from) * rowH;
            this.addRenderableWidget(new FlatButton(mx, yy, mw - 20, 20,
                    () -> m.isLocked() ? m.name + " (always)" : m.name,
                    () -> m.isEnabled(),
                    () -> m.toggle()));
            this.addRenderableWidget(new FlatButton(mx + mw - 18, yy, 18, 20, () -> ">", () -> selected == m, () -> {
                selected = m;
                lastSelected = m;
                settingPage = 0;
                this.rebuildWidgets();
            }));
        }
        if (maxPage > 0) {
            this.addRenderableWidget(new FlatButton(mx, py + ph - 28, mw / 2 - 1, 14, () -> "Up", () -> false, () -> {
                modulePage = Math.max(0, modulePage - 1);
                this.rebuildWidgets();
            }));
            this.addRenderableWidget(new FlatButton(mx + mw / 2 + 1, py + ph - 28, mw / 2 - 1, 14, () -> "Down", () -> false, () -> {
                modulePage = Math.min(maxPage, modulePage + 1);
                this.rebuildWidgets();
            }));
        }

        // ---------------------------------------------------------- settings of the selected module
        int sx = px + 244, sw = pw - 244 - 8, sy = py + 34;
        int sRow = 22;
        int sRows = Math.max(3, (ph - 34 - 34) / sRow);
        if (selected != null) {
            List<Setting> list = selected.settings;
            int sMax = Math.max(0, (list.size() - 1) / sRows);
            settingPage = Math.min(settingPage, sMax);
            int sFrom = settingPage * sRows;
            int sTo = Math.min(list.size(), sFrom + sRows);
            for (int i = sFrom; i < sTo; i++) {
                Setting s = list.get(i);
                int yy = sy + (i - sFrom) * sRow;
                if (s instanceof Setting.Bool b) {
                    this.addRenderableWidget(new FlatButton(sx, yy, sw, 20, () -> b.name, () -> b.value, true, () -> b.toggle()));
                } else if (s instanceof Setting.Mode md) {
                    this.addRenderableWidget(new FlatButton(sx, yy, sw, 20, () -> md.name + ": " + md.get(), () -> false, () -> md.next()));
                } else if (s instanceof Setting.Num n) {
                    this.addRenderableWidget(new FlatSlider(sx, yy, sw, 20, n));
                }
            }
            if (sMax > 0) {
                this.addRenderableWidget(new FlatButton(sx, py + ph - 28, 40, 14, () -> "Up", () -> false, () -> {
                    settingPage = Math.max(0, settingPage - 1);
                    this.rebuildWidgets();
                }));
                this.addRenderableWidget(new FlatButton(sx + 42, py + ph - 28, 40, 14, () -> "Down", () -> false, () -> {
                    settingPage = Math.min(sMax, settingPage + 1);
                    this.rebuildWidgets();
                }));
            }
        }

        this.addRenderableWidget(new FlatButton(px + pw - 8 - 56, py + ph - 28, 56, 14, () -> "Done", () -> false, this::onClose));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        long now = Util.getMillis();

        graphics.text(this.font, "CATEGORIES", px + 8, py + 26, 0xFF8C8CA8, true);
        graphics.text(this.font, "MODULES", px + 100, py + 26, 0xFF8C8CA8, true);
        if (selected != null) {
            Draw.gradientText(graphics, this.font, selected.name.toUpperCase(), px + 244, py + 26, now, 0.5f, 255);

            String d = selected.description;
            while (d.length() > 4 && this.font.width(d) > pw - 20) d = d.substring(0, d.length() - 1);
            graphics.text(this.font, d, px + 8, py + ph - 12, 0xFFA8A8C8, true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;   // the world keeps running so you can watch the effects while you edit them
    }

    @Override
    public void onClose() {
        ModuleManager.save();
        this.minecraft.gui.setScreen(this.parent);
    }
}
