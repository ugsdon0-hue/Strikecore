package com.missileengineering.client.screen;

import com.missileengineering.MissileEngineering;
import com.missileengineering.part.PartDefinition;
import com.missileengineering.part.PartRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;

/**
 * The tablet screen (Stage 1).
 * Working apps: "Parts" (lists every loaded part) and "Diagnostics".
 * All other apps show an honest "not implemented yet" page.
 */
public class TabletScreen extends Screen {
    private static final int WIDTH = 380;
    private static final int HEIGHT = 230;
    private static final int SIDEBAR = 112;
    private static final int PAD = 8;
    private static final int HEADER = 20;
    private static final int TAB_TOP = 26;
    private static final int TAB_STEP = 20;

    private static final int COL_BORDER = 0xFF35C2FF;
    private static final int COL_PANEL = 0xF0101A2C;
    private static final int COL_HEADER = 0xFF0A1220;
    private static final int COL_LINE = 0xFF24344F;
    private static final int COL_ACCENT = 0xFF35C2FF;
    private static final int COL_TEXT = 0xFFE6EEF9;
    private static final int COL_DIM = 0xFF8FA3BF;
    private static final int COL_WARN = 0xFFFFC857;

    private record Line(String text, int color) {
    }

    private TabletApp selected = TabletApp.PARTS;
    private int left;
    private int top;
    private double scroll;
    private List<Line> partLines = List.of();

    public TabletScreen() {
        super(Component.translatable("screen." + MissileEngineering.MODID + ".tablet"));
    }

    @Override
    protected void init() {
        left = (this.width - WIDTH) / 2;
        top = (this.height - HEIGHT) / 2;

        int y = top + TAB_TOP;
        for (TabletApp app : TabletApp.values()) {
            addRenderableWidget(Button.builder(app.title(), button -> select(app))
                    .bounds(left + PAD + 4, y, SIDEBAR - PAD - 4, 18)
                    .build());
            y += TAB_STEP;
        }
        partLines = buildPartLines();
    }

    private void select(TabletApp app) {
        selected = app;
        scroll = 0;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        g.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, COL_BORDER);
        g.fill(left, top, left + WIDTH, top + HEIGHT, COL_PANEL);
        g.fill(left, top, left + WIDTH, top + HEADER, COL_HEADER);
        g.fill(left, top + HEADER, left + WIDTH, top + HEADER + 1, COL_LINE);
        g.fill(left + SIDEBAR, top + HEADER + 1, left + SIDEBAR + 1, top + HEIGHT, COL_LINE);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick); // background + buttons

        g.drawString(this.font, this.title, left + PAD, top + 6, COL_ACCENT, false);
        g.drawString(this.font, selected.title(), left + SIDEBAR + PAD, top + 6, COL_TEXT, false);

        // marker next to the selected tab
        int markerY = top + TAB_TOP + selected.ordinal() * TAB_STEP;
        g.fill(left + PAD - 1, markerY, left + PAD + 2, markerY + 18, COL_ACCENT);

        int x = left + SIDEBAR + PAD;
        int y = top + HEADER + PAD;
        int w = WIDTH - SIDEBAR - 2 * PAD;
        int h = HEIGHT - HEADER - 2 * PAD;

        switch (selected) {
            case PARTS -> renderLines(g, partLines, x, y, w, h);
            case DIAGNOSTICS -> renderLines(g, buildDiagnosticsLines(), x, y, w, h);
            default -> renderPlanned(g, x, y, w);
        }
    }

    // ---------------------------------------------------------------- content

    private void renderPlanned(GuiGraphics g, int x, int y, int w) {
        g.drawString(this.font,
                Component.translatable("tablet." + MissileEngineering.MODID + ".planned", selected.stage()),
                x, y, COL_WARN, false);
        y += 16;
        for (FormattedCharSequence line : this.font.split(selected.description(), w)) {
            g.drawString(this.font, line, x, y, COL_DIM, false);
            y += 11;
        }
    }

    private void renderLines(GuiGraphics g, List<Line> lines, int x, int y, int w, int h) {
        final int lineHeight = 11;
        int contentHeight = lines.size() * lineHeight;
        double maxScroll = Math.max(0, contentHeight - h);
        scroll = Mth.clamp(scroll, 0, maxScroll);

        g.enableScissor(x, y, x + w, y + h);
        int ly = y - (int) scroll;
        for (Line line : lines) {
            if (ly + lineHeight >= y && ly <= y + h) {
                g.drawString(this.font, this.font.plainSubstrByWidth(line.text(), w - 8), x, ly, line.color(), false);
            }
            ly += lineHeight;
        }
        g.disableScissor();

        if (maxScroll > 0) {
            int barHeight = Math.max(12, (int) (h * (h / (double) contentHeight)));
            int barY = y + (int) ((h - barHeight) * (scroll / maxScroll));
            g.fill(x + w - 3, barY, x + w, barY + barHeight, COL_ACCENT);
        }
    }

    private Optional<Registry<PartDefinition>> partRegistry() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return Optional.empty();
        }
        return PartRegistry.find(this.minecraft.level.registryAccess());
    }

    private List<Line> buildPartLines() {
        List<Line> lines = new ArrayList<>();
        Optional<Registry<PartDefinition>> registry = partRegistry();
        if (registry.isEmpty() || registry.get().size() == 0) {
            lines.add(new Line(tr("parts.none"), COL_DIM));
            return lines;
        }

        List<Map.Entry<ResourceKey<PartDefinition>, PartDefinition>> entries = new ArrayList<>(registry.get().entrySet());
        entries.sort((a, b) -> {
            int byCategory = Integer.compare(a.getValue().category().ordinal(), b.getValue().category().ordinal());
            return byCategory != 0 ? byCategory : a.getKey().location().compareTo(b.getKey().location());
        });

        lines.add(new Line(tr("parts.count", entries.size()), COL_DIM));
        lines.add(new Line("", COL_TEXT));

        for (Map.Entry<ResourceKey<PartDefinition>, PartDefinition> entry : entries) {
            ResourceLocation id = entry.getKey().location();
            PartDefinition part = entry.getValue();

            lines.add(new Line(PartRegistry.displayName(id).getString()
                    + "  [" + part.category().displayName().getString() + "]", COL_ACCENT));
            lines.add(new Line("  " + tr("parts.dims", fmt(part.massKg()), fmt(part.lengthM()), fmt(part.diameterM())), COL_TEXT));

            List<String> stats = part.stats().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> e.getKey() + " = " + fmt(e.getValue()))
                    .toList();
            for (int i = 0; i < stats.size(); i += 2) {
                String chunk = String.join("   ", stats.subList(i, Math.min(i + 2, stats.size())));
                lines.add(new Line("  " + chunk, COL_DIM));
            }
            if (!part.provides().isEmpty()) {
                lines.add(new Line("  " + tr("parts.provides", String.join(", ", part.provides())), COL_DIM));
            }
            if (!part.requires().isEmpty()) {
                lines.add(new Line("  " + tr("parts.requires", String.join(", ", part.requires())), COL_DIM));
            }
            if (!part.conflictsWith().isEmpty()) {
                lines.add(new Line("  " + tr("parts.conflicts", String.join(", ", part.conflictsWith())), COL_DIM));
            }
            lines.add(new Line("", COL_TEXT));
        }
        return lines;
    }

    private List<Line> buildDiagnosticsLines() {
        List<Line> lines = new ArrayList<>();
        int partCount = partRegistry().map(Registry::size).orElse(0);
        lines.add(new Line(tr("diag.parts", partCount), COL_TEXT));
        lines.add(new Line(tr("diag.create", yesNo(ModList.get().isLoaded("create"))), COL_TEXT));
        lines.add(new Line(tr("diag.cbc", yesNo(ModList.get().isLoaded("createbigcannons"))), COL_TEXT));
        lines.add(new Line("", COL_TEXT));
        lines.add(new Line(tr("diag.note"), COL_DIM));
        return lines;
    }

    // ---------------------------------------------------------------- helpers

    private static String tr(String key, Object... args) {
        return Component.translatable("tablet." + MissileEngineering.MODID + "." + key, args).getString();
    }

    private static String yesNo(boolean value) {
        return Component.translatable("tablet." + MissileEngineering.MODID + (value ? ".yes" : ".no")).getString();
    }

    private static String fmt(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= scrollY * 14;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // pressing the inventory key (default: E) closes the tablet
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
