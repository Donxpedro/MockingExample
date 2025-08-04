package com.example;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class BookingTest {

    @Test
    void testBookingCreation() {
        LocalDateTime now = LocalDateTime.now();
        Booking booking = new Booking("1", "101", now, now.plusHours(2));
        
        assertEquals("1", booking.getId());
        assertEquals("101", booking.getRoomId());
        assertEquals(now, booking.getStartTime());
        assertEquals(now.plusHours(2), booking.getEndTime());
    }

    @Test
    void testOverlaps() {
        LocalDateTime baseTime = LocalDateTime.of(2023, 1, 1, 10, 0);
        Booking booking = new Booking("1", "101", baseTime, baseTime.plusHours(2));
        
        // Test cases
        assertTrue(booking.overlaps(baseTime.plusHours(1), baseTime.plusHours(3))); // Overlap in middle
        assertTrue(booking.overlaps(baseTime.minusHours(1), baseTime.plusHours(1))); // Overlap at start
        assertTrue(booking.overlaps(baseTime.plusHours(1), baseTime.plusHours(1))); // Exact match
        assertFalse(booking.overlaps(baseTime.plusHours(3), baseTime.plusHours(4))); // After
        assertFalse(booking.overlaps(baseTime.minusHours(2), baseTime.minusHours(1))); // Before
    }
}