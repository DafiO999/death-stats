package dev.buildwithoutreason.deathstats.core;

/** Writes a time in ticks like a clock, so it needs no translated units: 4:07 or 1:23:45. */
public final class Playtime {
    private Playtime() {}

    public static String format(int ticks) {
        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int hours = minutes / 60;
        String end = twoDigits(seconds % 60);
        return hours > 0 ? hours + ":" + twoDigits(minutes % 60) + ":" + end : minutes + ":" + end;
    }

    private static String twoDigits(int number) {
        return number < 10 ? "0" + number : Integer.toString(number);
    }
}
