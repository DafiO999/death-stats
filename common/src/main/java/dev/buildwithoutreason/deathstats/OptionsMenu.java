package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Element;
import dev.buildwithoutreason.deathstats.core.Settings;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Everything that can be switched on and off besides the statistics. */
final class OptionsMenu extends Menu {
    private static final int BUTTON_WIDTH = 150;

    private final Settings settings = DeathStats.settings();
    private int added;

    @Override
    public Component title() {
        return Compat.translatable("deathstats.options");
    }

    @Override
    protected void build() {
        added = 0;
        toggle("deathstats.options.enabled", settings::enabled, settings::toggleEnabled);
        option(() -> Compat.translatable("deathstats.options.rows", settings.rows()), settings::nextRows);
        toggle("deathstats.options.title", Element.TITLE);
        toggle("deathstats.options.cause", Element.CAUSE);
        toggle("deathstats.options.score", Element.SCORE);
        toggle("deathstats.options.survived", Element.SURVIVED);
        toggle("deathstats.options.zeros", settings::zeros, settings::toggleZeros);
        toggle("deathstats.options.records", settings::records, settings::toggleRecords);
        toggle("deathstats.options.edit_button", settings::editButton, settings::toggleEditButton);
        button(Compat.translatable("controls.reset"), width / 2 - 155, height - 25, BUTTON_WIDTH, () -> {
            settings.resetOptions();
            host.reopen();
        });
        button(Compat.translatable("gui.done"), width / 2 + 5, height - 25, BUTTON_WIDTH, host::leave);
    }

    private void toggle(String key, Element element) {
        toggle(key, () -> settings.shows(element), () -> settings.show(element.id, !settings.shows(element)));
    }

    private void toggle(String key, BooleanSupplier isOn, Runnable toggle) {
        option(() -> CommonComponents.optionStatus(Compat.translatable(key), isOn.getAsBoolean()), toggle);
    }

    /** The options go in two columns, as in Minecraft's own. */
    private void option(Supplier<Component> label, Runnable change) {
        int x = added % 2 == 0 ? width / 2 - 155 : width / 2 + 5;
        Button[] button = new Button[1];
        button[0] = button(label.get(), x, height / 6 + 12 + added / 2 * 24, BUTTON_WIDTH, () -> {
            change.run();
            button[0].setMessage(label.get());
        });
        added++;
    }

    @Override
    public void draw(Canvas canvas, int mouseX, int mouseY) {
        canvas.centeredText(title(), width / 2, 15, PanelRenderer.WHITE);
    }
}
