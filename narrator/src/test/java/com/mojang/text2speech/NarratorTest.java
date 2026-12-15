package com.mojang.text2speech;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class NarratorTest {
    @Test
    public void silentNarratorNeverThrows() {
        Narrator narrator = Narrator.getNarrator();
        assertNotNull(narrator);
        assertNotNull(Narrator.EMPTY);
        assertNotNull(Narrator.LOGGER);
        narrator.say("x");
        narrator.say("x", true);
        narrator.say("x", true, 1f);
        narrator.clear();
        narrator.destroy();
        assertFalse(narrator.active());
        assertFalse(narrator.isActive());
    }
}
