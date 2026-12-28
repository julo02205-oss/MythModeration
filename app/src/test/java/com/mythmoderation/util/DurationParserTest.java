package com.mythmoderation.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DurationParserTest {
    @Test
    void parsesCompoundAndPermanentDurations() {
        assertEquals(1_500_000L, DurationParser.parse("25m"));
        assertEquals(90_000_000L, DurationParser.parse("1d1h"));
        assertEquals(-1L, DurationParser.parse("permanent"));
        assertTrue(DurationParser.isValidDuration("7d"));
    }
}
