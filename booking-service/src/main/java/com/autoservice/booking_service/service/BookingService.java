package com.autoservice.booking_service.service;

import com.autoservice.booking_service.client.VehicleClient;
import com.autoservice.booking_service.dto.BookingRequest;
import com.autoservice.booking_service.entity.Booking;
import com.autoservice.booking_service.repository.BookingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleClient vehicleClient
    ) {
        this.bookingRepository = bookingRepository;
        this.vehicleClient = vehicleClient;
    }

    public Booking createBooking(BookingRequest request, String renterEmail) {
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date must be after start date"
            );
        }

        vehicleClient.verifyVehicleExists(request.getVehicleId());

        boolean alreadyBooked = bookingRepository.existsOverlappingBooking(
                request.getVehicleId(),
                request.getStartDate(),
                request.getEndDate(),
                Booking.BookingStatus.CANCELLED
        );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vehicle is already booked for the requested dates"
            );
        }

        Booking booking = new Booking();
        booking.setVehicleId(request.getVehicleId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setRenterEmail(renterEmail);

        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsForRenter(String renterEmail) {
        return bookingRepository.findAllByRenterEmail(renterEmail);
    }

    public Booking getBookingForRenter(Long id, String renterEmail) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        verifyRenter(booking, renterEmail);
        return booking;
    }

    public Booking cancelBooking(Long id, String renterEmail) {
        Booking booking = getBookingForRenter(id, renterEmail);
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    private void verifyRenter(Booking booking, String renterEmail) {
        if (!Objects.equals(booking.getRenterEmail(), renterEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this booking"
            );
        }
    }
}