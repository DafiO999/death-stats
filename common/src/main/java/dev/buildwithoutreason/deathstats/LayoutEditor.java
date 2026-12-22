package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Box;
import dev.buildwithoutreason.deathstats.core.Drag;
import dev.buildwithoutreason.deathstats.core.Element;
import dev.buildwithoutreason.deathstats.core.PanelLayout;
import dev.buildwithoutreason.deathstats.core.Settings;
import dev.buildwithoutreason.deathstats.core.Spot;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Shows the death screen as it will look, and lets the player drag its parts around. */
final class LayoutEditor extends Menu {
    /** Something that can be moved. */
    private static final class Part {
        final String id;
        final Box box;
        /** Its usual place, or null for a statistic of its own. */
        final Box home;

        Part(String id, Box box, Box home) {
            this.id = id;
            this.box = box;
            this.home = home;
        }
    }

    private static final Component HINT = Compat.translatable("deathstats.editor.hint");
    private static final int FAINT = 0x50FFFFFF;
    /** How far the mouse moves before a statistic leaves the others, so that a click doesn't tear it out. */
    private static final int TEAR = 4;
    /** Above the screen, for the toolbar while something is dragged. */
    private static final int HIDDEN = -100;

    private final Settings settings = DeathStats.settings();
    private final Component title = Compat.translatable("deathScreen.title");
    private final Component cause = Compat.translatable("death.attack.generic", Minecraft.getInstance().getUser().getName());
    private final Component score = score();

    private LifeSummary summary;
    private PanelLayout layout;
    /** The ones in front go first. */
    private final List<Part> parts = new ArrayList<>();
    private final List<Button> toolbar = new ArrayList<>();
    private Box toolbarBox;
    private Button respawn;
    private Button titleScreen;

    private String selected;
    private Drag drag;
    private double pressX;
    private double pressY;

    /** Newer versions have a text for the whole line, and don't load the one for the word alone. */
    private static Component score() {
        String number = ChatFormatting.YELLOW + "0";
        return Language.getInstance().has("deathScreen.score.value")
                ? Compat.translatable("deathScreen.score.value", number)
                : Compat.literal(Compat.translatable("deathScreen.score").getString() + ": " + number);
    }

    @Override
    public Component title() {
        return Compat.translatable("deathstats.editor");
    }

    @Override
    public boolean isPreview() {
        return true;
    }

    @Override
    protected void build() {
        drag = null;
        toolbar.clear();
        // These only show where the buttons go. Clicks on them move them instead.
        respawn = button(Compat.translatable("deathScreen.respawn"), 0, 0, PanelLayout.BUTTON_WIDTH, () -> {});
        titleScreen = button(Compat.translatable("deathScreen.titleScreen"), 0, 0, PanelLayout.BUTTON_WIDTH, () -> {});
        int space = Math.min(94, (width - 8) / 4);
        int x = width / 2 - 2 * space;
        addTool(Compat.translatable("gui.stats"), x, space, () -> show(new StatisticsMenu(), (Screen) host));
        addTool(Compat.translatable("deathstats.options"), x + space, space, () -> show(new OptionsMenu(), (Screen) host));
        addTool(Compat.translatable("controls.reset"), x + 2 * space, space, () -> {
            settings.resetPlaces();
            selected = null;
            arrange();
        });
        addTool(Compat.translatable("gui.done"), x + 3 * space, space, host::leave);
        toolbarBox = new Box(x, 0, 4 * space, PanelLayout.BUTTON_HEIGHT);
        arrange();
    }

    private void addTool(Component label, int x, int space, Runnable action) {
        toolbar.add(button(label, x + 2, 0, space - 4, action));
    }

    /** Puts everything where the settings say. */
    private void arrange() {
        summary = LifeSummary.example(DeathStats.life(), settings);
        layout = PanelLayout.fit(settings, width, height, summary.widths(font));
        parts.clear();
        for (LifeSummary.Line line : summary.moved()) {
            parts.add(new Part(line.id, layout.moved(line.id, line.width(font)), null));
        }
        addPart(Element.TITLE, 2 * font.width(title));
        addPart(Element.CAUSE, font.width(cause));
        addPart(Element.SCORE, font.width(score));
        addPart(Element.SURVIVED, PanelRenderer.survivedWidth(font, summary));
        addPart(Element.BUTTONS, 0);
        if (layout.shown() > 0) addPart(Element.STATISTICS, 0);

        Box row = layout.box(Element.BUTTONS, 0);
        Compat.place(respawn, new Box(row.x, row.y, PanelLayout.BUTTON_WIDTH, row.height));
        Compat.place(titleScreen, new Box(row.x + row.width - PanelLayout.BUTTON_WIDTH, row.y, PanelLayout.BUTTON_WIDTH, row.height));
        if (drag == null) placeToolbar();
    }

    private void addPart(Element element, int width) {
        if (settings.shows(element)) parts.add(new Part(element.id, layout.box(element, width), layout.home(element, width)));
    }

    /** The toolbar goes to the top if it would cover something at the bottom. */
    private void placeToolbar() {
        Box bottom = toolbarBox.at(toolbarBox.x, height - 24);
        Box top = toolbarBox.at(toolbarBox.x, 4);
        moveToolbar(isFree(bottom) || !isFree(top) ? bottom.y : top.y);
    }

    private void moveToolbar(int y) {
        toolbarBox = toolbarBox.at(toolbarBox.x, y);
        for (Button tool : toolbar) {
            Box box = Compat.box(tool);
            Compat.place(tool, box.at(box.x, y));
        }
    }

    private boolean isFree(Box box) {
        return parts.stream().noneMatch(part -> part.box.overlaps(box));
    }

    private Part part(String id) {
        for (Part part : parts) {
            if (part.id.equals(id)) return part;
        }
        return null;
    }

    private Part partAt(double x, double y) {
        for (Part part : parts) {
            if (part.box.contains(x, y)) return part;
        }
        return null;
    }

    /** @return the statistic among the others at a point, or null */
    private LifeSummary.Line lineAt(double x, double y) {
        for (int i = 0; i < layout.shown(); i++) {
            LifeSummary.Line line = summary.lines().get(i);
            if (layout.cell(i, line.width(font)).contains(x, y)) return line;
        }
        return null;
    }

    private Box lineBox(String id) {
        for (int i = 0; i < layout.shown(); i++) {
            LifeSummary.Line line = summary.lines().get(i);
            if (line.id.equals(id)) return layout.cell(i, line.width(font));
        }
        return null;
    }

    @Override
    public boolean press(double x, double y, boolean left, boolean right) {
        if (drag != null) return true;
        if (toolbarBox.contains(x, y)) return false;
        Part part = partAt(x, y);
        selected = part == null ? null : part.id;
        Box box = part == null ? null : part.box;
        if (right && part != null && part.home != null) {
            LifeSummary.Line line = part.id.equals(Element.STATISTICS.id) ? lineAt(x, y) : null;
            selected = line == null ? null : line.id;
            box = line == null ? null : lineBox(line.id);
        }
        if (box == null || !left && !right) return part != null;
        drag = new Drag(box, x, y);
        pressX = x;
        pressY = y;
        return true;
    }

    @Override
    public boolean drag(double x, double y) {
        if (drag == null) return false;
        Part part = part(selected);
        if (part == null && Math.abs(x - pressX) < TEAR && Math.abs(y - pressY) < TEAR) return true;
        Box size = part == null ? lineBox(selected) : part.box;
        if (size != null) put(size, part == null ? null : part.home, drag.move(size, part == null ? null : part.home, x, y, width, height));
        moveToolbar(HIDDEN);
        return true;
    }

    private void put(Box size, Box home, Box box) {
        if (home != null && box.x == home.x && box.y == home.y) settings.putBack(selected);
        else settings.put(selected, Spot.of(size.at(box.x, box.y), width, height));
        arrange();
    }

    @Override
    public void release() {
        if (drag == null) return;
        drag = null;
        Part part = part(selected);
        if (part != null && isOverStatistics(part)) {
            LifeSummary.Line target = lineAt(part.box.centerX(), part.box.y + part.box.height / 2.0);
            if (target != null) settings.move(StatKind.ids(), part.id, target.id);
            settings.putBack(part.id);
            selected = null;
        }
        arrange();
    }

    /** A statistic dropped onto the others joins them again. */
    private boolean isOverStatistics(Part part) {
        return part.home == null
                && layout.box(Element.STATISTICS, 0).contains(part.box.centerX(), part.box.y + part.box.height / 2.0);
    }

    @Override
    public boolean nudge(int x, int y) {
        Part part = part(selected);
        if (part == null || drag != null) return false;
        put(part.box, part.home, part.box.at(clamp(part.box.x + x, width - part.box.width), clamp(part.box.y + y, height - part.box.height)));
        return true;
    }

    private static int clamp(int position, int space) {
        return Math.max(0, Math.min(position, space));
    }

    @Override
    public void drawBehind(Canvas canvas) {
        canvas.gradient(width, height, 0x60500000, 0xA0803030);
        if (settings.shows(Element.TITLE)) {
            Box box = layout.box(Element.TITLE, 2 * font.width(title));
            canvas.largeText(title.getString(), box.x, box.y, PanelRenderer.WHITE);
        }
        drawText(canvas, Element.CAUSE, cause);
        drawText(canvas, Element.SCORE, score);
        PanelRenderer.draw(canvas, font, summary, layout, settings);
    }

    private void drawText(Canvas canvas, Element element, Component text) {
        if (!settings.shows(element)) return;
        Box box = layout.box(element, font.width(text));
        canvas.centeredText(text, box.centerX(), box.y, PanelRenderer.WHITE);
    }

    @Override
    public void draw(Canvas canvas, int mouseX, int mouseY) {
        Part held = drag == null ? null : part(selected);
        Part hovered = drag != null || toolbarBox.contains(mouseX, mouseY) ? null : partAt(mouseX, mouseY);
        for (Part part : parts) {
            boolean target = held != null && part.id.equals(Element.STATISTICS.id) && isOverStatistics(held);
            canvas.frame(part.box, part.id.equals(selected) ? PanelRenderer.YELLOW : part == hovered || target ? PanelRenderer.WHITE : FAINT);
        }
        if (held != null) {
            if (held.box.x == (width - held.box.width) / 2) canvas.fill(width / 2, 0, 1, height, FAINT);
            return;
        }
        int hintY = toolbarBox.y > height / 2 ? toolbarBox.y - 12 : toolbarBox.y + 24;
        int hintWidth = font.width(HINT);
        if (isFree(new Box((width - hintWidth) / 2, hintY, hintWidth, 9))) canvas.centeredText(HINT, width / 2, hintY, GRAY);
    }
}
