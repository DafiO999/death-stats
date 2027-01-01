package dev.buildwithoutreason.deathstats.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the player chose to see on the death screen, and where. Statistics and {@link Element}s go by their IDs.
 * Saved as JSON by its field names, so what a file leaves out stays as it is here.
 */
public final class Settings {
    public static final int MOST_ROWS = 4;

    private boolean enabled = true;
    private boolean editButton = true;
    /** Whether statistics that are zero are shown too. */
    private boolean zeros = false;
    /** Whether statistics that beat every earlier life are marked. */
    private boolean records = true;
    private int rows = 2;
    /** Only what the player switched on or off. */
    private Map<String, Boolean> shown = new LinkedHashMap<>();
    /** Every statistic known when the player last changed the order, or nothing. */
    private List<String> order = new ArrayList<>();
    private Map<String, Spot> places = new LinkedHashMap<>();

    /** Repairs what a file edited by hand can break. */
    public Settings repaired() {
        rows = Math.max(1, Math.min(rows, MOST_ROWS));
        if (shown == null) shown = new LinkedHashMap<>();
        if (order == null) order = new ArrayList<>();
        if (places == null) places = new LinkedHashMap<>();
        shown.values().removeIf(value -> value == null);
        order.removeIf(id -> id == null);
        places.values().removeIf(spot -> spot == null);
        places.replaceAll((id, spot) -> spot.onScreen());
        return this;
    }

    public boolean enabled() {
        return enabled;
    }

    public void toggleEnabled() {
        enabled = !enabled;
    }

    public boolean editButton() {
        return editButton;
    }

    public void toggleEditButton() {
        editButton = !editButton;
    }

    public boolean zeros() {
        return zeros;
    }

    public void toggleZeros() {
        zeros = !zeros;
    }

    public boolean records() {
        return records;
    }

    public void toggleRecords() {
        records = !records;
    }

    /** How many rows of statistics there can be. */
    public int rows() {
        return rows;
    }

    public void nextRows() {
        rows = rows % MOST_ROWS + 1;
    }

    public boolean shows(Element element) {
        return shows(element.id, true);
    }

    public boolean shows(String id, boolean byDefault) {
        return shown.getOrDefault(id, byDefault);
    }

    public void show(String id, boolean show) {
        shown.put(id, show);
    }

    /** @return where the player put it, or null if it is in its usual place */
    public Spot place(String id) {
        return places.get(id);
    }

    public void put(String id, Spot spot) {
        places.put(id, spot);
    }

    public void putBack(String id) {
        places.remove(id);
    }

    /**
     * Puts statistics in the player's order.
     *
     * @param known every statistic in the usual order. One that the player hasn't ordered yet, for example from a mod
     *              added later, goes after the one that it usually follows.
     */
    public List<String> ordered(List<String> known) {
        Set<String> all = new HashSet<>(known);
        // A file edited by hand can name a statistic twice.
        Set<String> placed = new HashSet<>();
        List<String> result = new ArrayList<>();
        for (String id : order) {
            if (all.contains(id) && placed.add(id)) result.add(id);
        }
        String previous = null;
        for (String id : known) {
            if (placed.add(id)) result.add(result.indexOf(previous) + 1, id);
            previous = id;
        }
        return result;
    }

    /** Moves a statistic to where another one is. Those of mods that aren't there now keep their order for later. */
    public void move(List<String> known, String id, String target) {
        List<String> result = ordered(known);
        int to = result.indexOf(target);
        if (to < 0 || !result.remove(id)) return;
        result.add(to, id);
        for (String other : order) {
            if (!result.contains(other)) result.add(other);
        }
        order = result;
    }

    public void resetPlaces() {
        places.clear();
    }

    /** Shows the usual statistics in the usual order. */
    public void resetStatistics() {
        order.clear();
        shown.keySet().removeIf(id -> !isElement(id));
    }

    /** Resets everything but the places and the statistics. */
    public void resetOptions() {
        Settings usual = new Settings();
        enabled = usual.enabled;
        editButton = usual.editButton;
        zeros = usual.zeros;
        records = usual.records;
        rows = usual.rows;
        shown.keySet().removeIf(Settings::isElement);
    }

    private static boolean isElement(String id) {
        for (Element element : Element.values()) {
            if (element.id.equals(id)) return true;
        }
        return false;
    }
}
