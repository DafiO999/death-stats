package dev.buildwithoutreason.deathstats.core;

/** Moves a box with the mouse. It stays on the screen and snaps to its usual place, the middle and the edges. */
public final class Drag {
    private static final int SNAP = 4;
    /** The space to leave at the edges of the screen. */
    private static final int MARGIN = 4;

    private final double grabX;
    private final double grabY;

    /** @param box what the mouse took hold of at a point */
    public Drag(Box box, double mouseX, double mouseY) {
        grabX = mouseX - box.x;
        grabY = mouseY - box.y;
    }

    /**
     * @param size a box of the size it has now
     * @param home its usual place, or null if it has none
     */
    public Box move(Box size, Box home, double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = (int) Math.round(mouseX - grabX);
        int y = (int) Math.round(mouseY - grabY);
        int right = screenWidth - size.width;
        int bottom = screenHeight - size.height;
        return size.at(
                clamp(snap(x, home == null ? right / 2 : home.x, right / 2, MARGIN, right - MARGIN), right),
                clamp(snap(y, home == null ? bottom / 2 : home.y, MARGIN, bottom - MARGIN), bottom));
    }

    /** Goes to the first of the places that is near. */
    private static int snap(int position, int... places) {
        for (int place : places) {
            if (Math.abs(position - place) <= SNAP) return place;
        }
        return position;
    }

    private static int clamp(int position, int space) {
        return Math.max(0, Math.min(position, space));
    }
}
