package dev.buildwithoutreason.deathstats.core;

import java.util.Locale;

/** The parts of the death screen that the player can move, from top to bottom. */
public enum Element {
    TITLE, CAUSE, SCORE,
    /** The time survived in large text. */
    SURVIVED,
    /** The statistics that weren't moved on their own. */
    STATISTICS,
    BUTTONS;

    /** The name in the settings file. */
    public final String id = name().toLowerCase(Locale.ROOT);
}
