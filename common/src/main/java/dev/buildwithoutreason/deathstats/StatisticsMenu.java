package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import dev.buildwithoutreason.deathstats.core.Settings;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Chooses which statistics the death screen shows, and in which order. */
final class StatisticsMenu extends Menu {
    private static final int TOP = 40;
    private static final int BOTTOM = 30;
    private static final int ROW = 22;
    private static final int NAME_WIDTH = 210;
    private static final int ARROW = 20;

    private final Settings settings = DeathStats.settings();
    private int page;
    private int pages;
    private LifeSummary.Line[] lines;
    private int left;

    @Override
    public Component title() {
        return Compat.translatable("gui.stats");
    }

    @Override
    protected void build() {
        List<String> ids = settings.ordered(StatKind.ids());
        int rows = Math.max(1, (height - TOP - BOTTOM) / ROW);
        pages = (ids.size() + rows - 1) / rows;
        page = Math.max(0, Math.min(page, pages - 1));
        left = (width - NAME_WIDTH - 3 * ARROW - 6) / 2 + 10;
        int first = page * rows;
        lines = new LifeSummary.Line[Math.min(rows, ids.size() - first)];
        for (int i = 0; i < lines.length; i++) {
            int index = first + i;
            int y = TOP + i * ROW;
            StatKind kind = StatKind.all().get(ids.get(index));
            lines[i] = LifeSummary.Line.icon(kind);
            Button[] toggle = new Button[1];
            toggle[0] = button(label(kind), left, y, NAME_WIDTH, () -> {
                settings.show(kind.id, !settings.shows(kind.id, kind.usual));
                toggle[0].setMessage(label(kind));
            });
            int arrows = left + NAME_WIDTH + 2;
            arrow("\u2912", arrows, y, kind.id, index > 0 ? ids.get(0) : null);
            arrow("\u2191", arrows + ARROW + 2, y, kind.id, index > 0 ? ids.get(index - 1) : null);
            arrow("\u2193", arrows + 2 * (ARROW + 2), y, kind.id, index + 1 < ids.size() ? ids.get(index + 1) : null);
        }
        int y = height - 25;
        button(Compat.literal("<"), width / 2 - 155, y, 20, () -> turn(-1)).active = page > 0;
        button(Compat.literal(">"), width / 2 - 85, y, 20, () -> turn(1)).active = page < pages - 1;
        button(Compat.translatable("controls.reset"), width / 2 - 55, y, 100, () -> {
            settings.resetStatistics();
            host.reopen();
        });
        button(Compat.translatable("gui.done"), width / 2 + 55, y, 100, host::leave);
    }

    private Component label(StatKind kind) {
        return CommonComponents.optionStatus(kind.label(), settings.shows(kind.id, kind.usual));
    }

    /** @param target the statistic to take the place of, or null if it is there already */
    private void arrow(String label, int x, int y, String id, String target) {
        button(Compat.literal(label), x, y, ARROW, () -> {
            settings.move(StatKind.ids(), id, target);
            host.reopen();
        }).active = target != null;
    }

    private void turn(int by) {
        page = Math.max(0, Math.min(page + by, pages - 1));
        host.reopen();
    }

    @Override
    public boolean scroll(double amount) {
        turn(amount > 0 ? -1 : 1);
        return true;
    }

    @Override
    public void draw(Canvas canvas, int mouseX, int mouseY) {
        canvas.centeredText(title(), width / 2, 10, PanelRenderer.WHITE);
        canvas.centeredText(Compat.translatable("deathstats.statistics.hint", settings.rows() * PanelLayout.COLUMNS), width / 2, 24, GRAY);
        for (int i = 0; i < lines.length; i++) lines[i].drawIcon(canvas, left - 20, TOP + i * ROW + 2);
        canvas.centeredText(Compat.literal((page + 1) + "/" + pages), width / 2 - 110, height - 19, PanelRenderer.WHITE);
    }
}
