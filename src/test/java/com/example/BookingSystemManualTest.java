package com.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class BookingSystemManualTest {
    
    @Test
    void bookRoom_WithManualTestDoubles() {
        // 1. Create manual test doubles
        TimeProviderStub timeProvider = new TimeProviderStub();
        RoomRepositorySpy roomRepository = new RoomRepositorySpy();
        NotificationServiceStub notificationService = new NotificationServiceStub();
        
        // 2. Initialize system with manual doubles
        BookingSystem bookingSystem = new BookingSystem(
            timeProvider, 
            roomRepository, 
            notificationService
        );

        // 3. Setup test data
        timeProvider.setCurrentTime(LocalDateTime.now());
        roomRepository.addRoom(new Room("101", "Conference Room"));

        // 4. Test
        boolean result = bookingSystem.bookRoom(
            "101", 
            timeProvider.getCurrentTime().plusHours(1),
            timeProvider.getCurrentTime().plusHours(2)
        );

        // 5. Verify
        assertTrue(result);
        assertTrue(roomRepository.saveCalled); // Verify spy tracked call
        assertEquals(1, notificationService.bookingConfirmationsSent); // Verify stub
    }
}

// Manual implementations (place in same file)
class TimeProviderStub implements TimeProvider {
    private LocalDateTime currentTime;
    public void setCurrentTime(LocalDateTime time) { this.currentTime = time; }
    @Override public LocalDateTime getCurrentTime() { return currentTime; }
}

class RoomRepositorySpy implements RoomRepository {
    public boolean saveCalled = false;
    private final List<Room> rooms = new ArrayList<>();
    public void addRoom(Room room) { rooms.add(room); }
    @Override public Optional<Room> findById(String id) { 
        return rooms.stream().filter(r -> r.getId().equals(id)).findFirst(); 
    }
    @Override public List<Room> findAll() { return new ArrayList<>(rooms); }
    @Override public void save(Room room) { saveCalled = true; } // Spy tracks this
}

class NotificationServiceStub implements NotificationService {
    public int bookingConfirmationsSent = 0;
    @Override public void sendBookingConfirmation(Booking b) { bookingConfirmationsSent++; }
    @Override public void sendCancellationConfirmation(Booking b) { /* Not used here */ }
}