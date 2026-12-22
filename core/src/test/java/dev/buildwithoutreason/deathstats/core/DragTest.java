package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DragTest {
    private static final Box BOX = new Box(100, 50, 60, 20);
    private final Drag drag = new Drag(BOX, 110, 55);

    private Box move(Box home, double x, double y) {
        return drag.move(BOX, home, x, y, 400, 240);
    }

    @Test
    void followsTheMouseFromWhereItWasGrabbed() {
        Box moved = move(null, 87, 95);
        assertEquals(77, moved.x);
        assertEquals(90, moved.y);
        assertEquals(60, moved.width);
    }

    @Test
    void snapsBackHome() {
        Box moved = move(BOX, 113, 52);
        assertEquals(BOX.x, moved.x);
        assertEquals(BOX.y, moved.y);
    }

    @Test
    void snapsToTheMiddleAndTheEdges() {
        assertEquals(170, move(null, 182, 95).x);
        assertEquals(4, move(null, 11, 95).x);
        assertEquals(336, move(null, 349, 95).x);
        assertEquals(216, move(null, 87, 222).y);
    }

    @Test
    void staysOnTheScreen() {
        Box moved = move(null, -500, 900);
        assertEquals(0, moved.x);
        assertEquals(220, moved.y);
    }

    @Test
    void keepsItsPlaceInEveryWindowSize() {
        Spot corner = Spot.of(new Box(340, 220, 60, 20), 400, 240);
        Box wider = corner.place(new Box(0, 0, 90, 20), 960, 540);
        assertEquals(960, wider.x + wider.width);
        assertEquals(540, wider.y + wider.height);
        Box middle = Spot.of(new Box(170, 110, 60, 20), 400, 240).place(new Box(0, 0, 100, 20), 960, 540);
        assertEquals(480, middle.centerX());
        for (int x = 0; x <= 340; x++) {
            assertEquals(x, Spot.of(BOX.at(x, 7), 400, 240).place(BOX, 400, 240).x);
        }
    }
}
