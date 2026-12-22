package dev.buildwithoutreason.deathstats.core;

/**
 * Where the player put something, as the share of the free space to its left and above it: 0 is the left or top edge,
 * 0.5 the middle and 1 the right or bottom edge. So it stays on the screen in every window size, however wide it gets.
 * Saved as JSON by its field names.
 */
public final class Spot {
    private final double x;
    private final double y;

    public Spot(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public static Spot of(Box box, int screenWidth, int screenHeight) {
        return new Spot(share(box.x, screenWidth - box.width), share(box.y, screenHeight - box.height));
    }

    /** Puts a box of the same size here. */
    public Box place(Box box, int screenWidth, int screenHeight) {
        return box.at(position(x, screenWidth - box.width), position(y, screenHeight - box.height));
    }

    /** A spot in a file edited by hand can be anywhere. */
    Spot onScreen() {
        return new Spot(clamp(x), clamp(y));
    }

    private static double share(int position, int space) {
        return space <= 0 ? 0.5 : clamp((double) position / space);
    }

    private static int position(double share, int space) {
        return (int) Math.round(share * Math.max(0, space));
    }

    private static double clamp(double share) {
        return share >= 0 ? Math.min(share, 1) : 0;
    }
}
