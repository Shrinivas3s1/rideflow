package com.autoservice.booking_service.repository;

import com.autoservice.booking_service.entity.Booking;
import com.autoservice.booking_service.entity.Booking.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findAllByRenterEmail(String renterEmail);

    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM Booking b
            WHERE b.vehicleId = :vehicleId
              AND b.status <> :cancelledStatus
              AND b.startDate < :requestedEndDate
              AND b.endDate > :requestedStartDate
            """)
    boolean existsOverlappingBooking(
            @Param("vehicleId") Long vehicleId,
            @Param("requestedStartDate") LocalDate requestedStartDate,
            @Param("requestedEndDate") LocalDate requestedEndDate,
            @Param("cancelledStatus") BookingStatus cancelledStatus
    );
}