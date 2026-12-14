package com.karl.BookMyDoc.service;

import com.karl.BookMyDoc.dto.SlotRequest;
import com.karl.BookMyDoc.dto.SlotResponse;
import com.karl.BookMyDoc.entity.Slot;
import com.karl.BookMyDoc.entity.User;
import com.karl.BookMyDoc.enums.SlotStatus;
import com.karl.BookMyDoc.repository.SlotRepository;
import com.karl.BookMyDoc.repository.UserRepository;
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
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class SlotServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    SlotRepository slotRepository;

    @InjectMocks
    SlotService slotService;


    @BeforeEach
    public void setUp(){
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "arvindrajkarl@gmail.com",
                        null,
                        List.of()
                )
        );
    }

    @AfterEach
    public void clearUp(){
        SecurityContextHolder.clearContext();
    }

    @Test
    public void getSlots_shouldReturnSlotResponses(){
        Slot slot = new Slot(
                1L,
                null,
                LocalDateTime.of(2026, 11, 20, 10, 0),
                LocalDateTime.of(2026, 11, 20, 10, 30),
                SlotStatus.AVAILABLE
                );
        Mockito.when(slotRepository.getSlots(1L)).thenReturn(List.of(slot));
        List<SlotResponse> slotResponses = slotService.getSlots(1L);

        Assertions.assertEquals(1, slotResponses.size());
        Assertions.assertEquals(1L, slotResponses.get(0).getSlotId());
        Assertions.assertEquals(slot.getStartTime(), slotResponses.get(0).getStartTime());
        Assertions.assertEquals(slot.getEndTime(), slotResponses.get(0).getEndTime());
        Assertions.assertEquals(slot.getStatus(), slotResponses.get(0).getStatus());
    }

    @Test
    public void getSlots_shouldReturnEmptyList(){
        Mockito.when(slotRepository.getSlots(1L)).thenReturn(Collections.emptyList());
        List <SlotResponse> slotResponses = slotService.getSlots(1L);

        Assertions.assertTrue(slotResponses.isEmpty());
    }

    @Test
    public void getAvailableSlots_shouldReturnSlotResponses(){
        LocalDate date = LocalDate.of(2026, 11, 20);
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime nextDayStart = date.plusDays(1).atStartOfDay();

        Slot slot = new Slot(
                1L,
                null,
                LocalDateTime.of(2026, 11, 20, 10, 0),
                LocalDateTime.of(2026, 11, 20, 10, 30),
                SlotStatus.AVAILABLE
        );

        Mockito.when(slotRepository.findSlotsForDoctorOnDate(1L, dayStart, nextDayStart)).thenReturn(List.of(slot));

        List<SlotResponse> slotResponses = slotService.getAvailableSlots(1L, date);

        Assertions.assertEquals(1, slotResponses.size());
        Assertions.assertEquals(1L, slotResponses.get(0).getSlotId());
        Assertions.assertEquals(slot.getStartTime(), slotResponses.get(0).getStartTime());
        Assertions.assertEquals(slot.getEndTime(), slotResponses.get(0).getEndTime());
        Assertions.assertEquals(slot.getStatus(), slotResponses.get(0).getStatus());
    }

    @Test
    public void getAvailableSlots_shouldReturnEmptyList(){
        LocalDate date = LocalDate.of(2026, 11, 20);
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime nextDayStart = date.plusDays(1).atStartOfDay();

        Mockito.when(slotRepository.findSlotsForDoctorOnDate(1L, dayStart, nextDayStart)).thenReturn(List.of());
        List<SlotResponse> slotResponses = slotService.getAvailableSlots(1L, date);

        Assertions.assertTrue(slotResponses.isEmpty());
    }

    @Test
    public void createSlot_shouldCreateSlotSuccessfully() {
        SlotRequest slotRequest = new SlotRequest(
                LocalDateTime.of(2026, 11, 20, 10, 0),
                LocalDateTime.of(2026, 11, 20, 10, 30)
        );

        SlotResponse expectedResponse = new SlotResponse(
                null,
                LocalDateTime.of(2026, 11, 20, 10, 0),
                LocalDateTime.of(2026, 11, 20, 10, 30),
                SlotStatus.AVAILABLE
        );

        User user = new User(
                1L,
                "Karl Arvindraj",
                "arvindrajkarl@gmail.com",
                "DOCTOR",
                "Burlbed58#",
                LocalDateTime.of(2026, 11, 1, 9, 0)
        );

        List<Slot> slots = List.of(
                new Slot(
                        1L,
                        user,
                        LocalDateTime.of(2026, 11, 20, 9, 0),
                        LocalDateTime.of(2026, 11, 20, 9, 30),
                        SlotStatus.AVAILABLE
                ),
                new Slot(
                        2L,
                        user,
                        LocalDateTime.of(2026, 11, 20, 11, 0),
                        LocalDateTime.of(2026, 11, 20, 11, 30),
                        SlotStatus.BOOKED
                )
        );

        Mockito.when(userRepository.findByEmail("arvindrajkarl@gmail.com")).thenReturn(user);
        Mockito.when(slotRepository.getSlots(user.getU_id())).thenReturn(slots);

        SlotResponse slotResponse = slotService.createSlot(slotRequest);

        Assertions.assertEquals(expectedResponse.getSlotId(), slotResponse.getSlotId());
        Assertions.assertEquals(expectedResponse.getStatus(), slotResponse.getStatus());
        Assertions.assertEquals(expectedResponse.getStartTime(), slotResponse.getStartTime());
        Assertions.assertEquals(expectedResponse.getEndTime(), slotResponse.getEndTime());
    }

    @Test
    public void createSlot_shouldThrowExceptionWhenStartTimeIsAfterEndTime(){
        SlotRequest slotRequest = new SlotRequest(
                LocalDateTime.of(2026, 11, 20, 11, 0),
                LocalDateTime.of(2026, 11, 20, 10, 30));
        Assertions.assertThrows(ResponseStatusException.class, () -> slotService.createSlot(slotRequest));
    }

    //Unit test for private methods
    @Test
    public void testPrivateMethod_hasSlotOverlap() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method slotOverLap = SlotService.class.getDeclaredMethod("hasSlotOverlap", List.class, LocalDateTime.class, LocalDateTime.class);
        slotOverLap.setAccessible(true);

        //Existing slot timings
        Slot slot = new Slot();
        slot.setStartTime(LocalDateTime.of(2026, 1, 10, 10, 0));
        slot.setEndTime(LocalDateTime.of(2026, 1, 10, 11, 0));
        List<Slot> existingSlots = List.of(slot);

        //New slot which overlaps the existing slot
        LocalDateTime newStartTime = LocalDateTime.of(2026, 1, 10, 10, 30);
        LocalDateTime newEndTime = LocalDateTime.of(2026, 1, 10, 11, 30);

        Boolean overlap = (Boolean) slotOverLap.invoke(slotService, existingSlots, newStartTime, newEndTime);
        Assertions.assertTrue(overlap);
    }
}
