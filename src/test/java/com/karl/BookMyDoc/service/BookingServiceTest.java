package com.karl.BookMyDoc.service;

import com.karl.BookMyDoc.entity.Booking;
import com.karl.BookMyDoc.entity.Slot;
import com.karl.BookMyDoc.enums.BookingStatus;
import com.karl.BookMyDoc.enums.SlotStatus;
import com.karl.BookMyDoc.repository.BookingRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
    @Mock
    BookingRepository bookingRepository;

    @InjectMocks
    BookingService bookingService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "arvindrajkarl@gmail.com",
                        null,
                        List.of()
                )
        );
    }

    @AfterEach
    void clearUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void cancelBooking_shouldCancelBookingAndMakeSlotAvailable_whenBookingIsConfirmed(){
        Slot slot = new Slot();
        slot.setS_id(1L);
        slot.setStartTime(LocalDateTime.now().plusDays(1));
        slot.setEndTime(LocalDateTime.now().plusDays(1).plusMinutes(30));
        slot.setStatus(SlotStatus.BOOKED);

        Booking booking = new Booking();
        booking.setB_id(10L);
        booking.setSlot(slot);
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        booking.setBookedAt(LocalDateTime.now());

        Mockito.when(bookingRepository.findBookingByIdAndEmail(10L, "arvindrajkarl@gmail.com")).thenReturn(booking);
        bookingService.cancelBooking(10L);

        Assertions.assertEquals(BookingStatus.CANCELLED, booking.getBookingStatus());
        Assertions.assertEquals(SlotStatus.AVAILABLE, booking.getSlot().getStatus());
    }
}
