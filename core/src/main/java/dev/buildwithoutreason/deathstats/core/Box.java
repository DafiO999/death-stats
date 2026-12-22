package dev.buildwithoutreason.deathstats.core;

/** A part of the screen, from its top left corner. */
public final class Box {
    public final int x;
    public final int y;
    public final int width;
    public final int height;

    public Box(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** A box around a vertical line. */
    static Box around(int center, int y, int width, int height) {
        return new Box(center - width / 2, y, width, height);
    }

    public int centerX() {
        return x + width / 2;
    }

    public Box at(int x, int y) {
        return new Box(x, y, width, height);
    }

    public boolean contains(double pointX, double pointY) {
        return pointX >= x && pointX < x + width && pointY >= y && pointY < y + height;
    }

    public boolean overlaps(Box other) {
        return x < other.x + other.width && other.x < x + width && y < other.y + other.height && other.y < y + height;
    }
}
