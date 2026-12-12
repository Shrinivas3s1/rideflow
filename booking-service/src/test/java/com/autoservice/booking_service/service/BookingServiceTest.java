package com.autoservice.booking_service.service;

import com.autoservice.booking_service.client.VehicleClient;
import com.autoservice.booking_service.dto.BookingRequest;
import com.autoservice.booking_service.entity.Booking;
import com.autoservice.booking_service.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private VehicleClient vehicleClient;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void createsBookingWhenDatesAreAvailable() {
        Long vehicleId = 1L;
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = start.plusDays(2);

        when(bookingRepository.existsOverlappingBooking(
                vehicleId, start, end, Booking.BookingStatus.CANCELLED
        )).thenReturn(false);

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking saved = bookingService.createBooking(
                request(vehicleId, start, end),
                "renter@example.com"
        );

        assertEquals(vehicleId, saved.getVehicleId());
        assertEquals("renter@example.com", saved.getRenterEmail());
        assertEquals(start, saved.getStartDate());
        assertEquals(end, saved.getEndDate());
        assertEquals(Booking.BookingStatus.PENDING, saved.getStatus());

        verify(vehicleClient).verifyVehicleExists(vehicleId);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void rejectsOverlappingDates() {
        Long vehicleId = 1L;
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = start.plusDays(2);

        when(bookingRepository.existsOverlappingBooking(
                vehicleId, start, end, Booking.BookingStatus.CANCELLED
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.createBooking(
                        request(vehicleId, start, end),
                        "renter@example.com"
                )
        );

        assertEquals(409, exception.getStatusCode().value());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void preventsRenterFromCancellingAnotherRentersBooking() {
        Booking booking = new Booking();
        booking.setId(7L);
        booking.setRenterEmail("owner@example.com");

        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.cancelBooking(7L, "someone-else@example.com")
        );

        assertEquals(403, exception.getStatusCode().value());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void rejectsBookingWhenEndDateIsNotAfterStartDate() {
        Long vehicleId = 1L;
        LocalDate start = LocalDate.now().plusDays(10);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.createBooking(
                        request(vehicleId, start, start),
                        "renter@example.com"
                )
        );

        assertEquals(400, exception.getStatusCode().value());
        verifyNoInteractions(bookingRepository, vehicleClient);
    }

    @Test
    void allowsRenterToCancelTheirOwnBooking() {
        Booking booking = new Booking();
        booking.setId(7L);
        booking.setRenterEmail("owner@example.com");

        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking cancelled = bookingService.cancelBooking(7L, "owner@example.com");

        assertEquals(Booking.BookingStatus.CANCELLED, cancelled.getStatus());
        verify(bookingRepository).save(booking);
        verifyNoInteractions(vehicleClient);
    }

    private BookingRequest request(Long vehicleId, LocalDate start, LocalDate end) {
        BookingRequest request = new BookingRequest();
        request.setVehicleId(vehicleId);
        request.setStartDate(start);
        request.setEndDate(end);
        return request;
    }
}