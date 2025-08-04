package com.example;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

public class BookingSystemTest {

    private BookingSystem bookingSystem;
    
    @Mock
    private TimeProvider timeProvider;
    
    @Mock
    private RoomRepository roomRepository;
    
    @Mock
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        bookingSystem = new BookingSystem(timeProvider, roomRepository, notificationService);
    }

    @Test
    void testBookRoomSuccessfully() throws Exception {  // Added throws Exception
        LocalDateTime now = LocalDateTime.now();
        Room room = new Room("101", "Conference Room");
        
        when(timeProvider.getCurrentTime()).thenReturn(now);
        when(roomRepository.findById("101")).thenReturn(Optional.of(room));
        
        assertTrue(bookingSystem.bookRoom("101", now.plusHours(1), now.plusHours(2)));
        verify(notificationService).sendBookingConfirmation(any(Booking.class));
        verify(roomRepository).save(room);
    }

    

    @Test
    void testCancelBookingSuccessfully() throws Exception {  // Added throws Exception
        LocalDateTime now = LocalDateTime.now();
        Booking booking = new Booking("1", "101", now.plusHours(1), now.plusHours(2));
        Room room = new Room("101", "Conference Room");
        room.addBooking(booking);
        
        when(timeProvider.getCurrentTime()).thenReturn(now);
        when(roomRepository.findAll()).thenReturn(Collections.singletonList(room));
        
        assertTrue(bookingSystem.cancelBooking("1"));
        verify(notificationService).sendCancellationConfirmation(booking);
        verify(roomRepository).save(room);
    }
}