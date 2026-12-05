package com.autoservice.booking_service.controller;

import com.autoservice.booking_service.dto.BookingRequest;
import com.autoservice.booking_service.entity.Booking;
import com.autoservice.booking_service.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication
    ) {
        String renterEmail = authentication.getName();
        return bookingService.createBooking(request, renterEmail);
    }

    @GetMapping
    public List<Booking> getMyBookings(Authentication authentication) {
        String renterEmail = authentication.getName();
        return bookingService.getBookingsForRenter(renterEmail);
    }

    @GetMapping("/{id}")
    public Booking getBooking(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String renterEmail = authentication.getName();
        return bookingService.getBookingForRenter(id, renterEmail);
    }

    @PatchMapping("/{id}/cancel")
    public Booking cancelBooking(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String renterEmail = authentication.getName();
        return bookingService.cancelBooking(id, renterEmail);
    }
}