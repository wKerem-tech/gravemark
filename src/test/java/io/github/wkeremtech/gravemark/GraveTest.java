package io.github.wkeremtech.gravemark;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GraveTest {
    private static Grave at(int x, int z) {
        Grave grave = new Grave();
        grave.dimension = "minecraft:overworld";
        grave.x = x;
        grave.z = z;
        return grave;
    }

    @Test
    void arrowFollowsTheGameYaw() {
        Grave south = at(0, 100);
        assertEquals("↑", south.arrow(0.5, 0.5, 0));
        assertEquals("↓", south.arrow(0.5, 0.5, 180));
        assertEquals("↓", south.arrow(0.5, 0.5, -180));
        assertEquals("←", south.arrow(0.5, 0.5, 90), "looking west, south is on the left");
        assertEquals("→", south.arrow(0.5, 0.5, -90), "looking east, south is on the right");
        assertEquals("↑", south.arrow(0.5, 0.5, 720));
        assertEquals("↗", at(-100, 100).arrow(0.5, 0.5, 0));
    }

    @Test
    void itemsOnlyAgeWhileLoaded() {
        Grave grave = at(0, 0);
        grave.age("minecraft:overworld", 5, 5, 10);
        assertEquals(5999, grave.ticksLeft);
        grave.age("minecraft:the_nether", 5, 5, 10);
        grave.age("minecraft:overworld", 16 * 11, 0, 10);
        assertEquals(5999, grave.ticksLeft);
        grave.age("minecraft:overworld", -16 * 10, 0, 10);
        assertEquals(5998, grave.ticksLeft);
        grave.ticksLeft = 0;
        grave.age("minecraft:overworld", 0, 0, 10);
        assertEquals(0, grave.ticksLeft);
    }

    @Test
    void clockReadsLikeAClock() {
        Grave grave = at(0, 0);
        assertEquals("5:00", grave.clock());
        grave.ticksLeft = 1;
        assertEquals("0:01", grave.clock());
        grave.ticksLeft = 1299;
        assertEquals("1:05", grave.clock());
    }
}
