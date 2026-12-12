package com.autoservice.vehicleservice.service;

import com.autoservice.vehicleservice.dto.VehicleRequest;
import com.autoservice.vehicleservice.entity.Vehicle;
import com.autoservice.vehicleservice.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void createsVehicleAndAssignsOwner() {
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vehicle result = vehicleService.createVehicle(
                request("Toyota", "Camry", "Sedan", "55.00"),
                "owner@example.com"
        );

        assertEquals("Toyota", result.getMake());
        assertEquals("Camry", result.getModel());
        assertEquals("Sedan", result.getVehicleType());
        assertEquals(new BigDecimal("55.00"), result.getDailyRate());
        assertEquals("owner@example.com", result.getOwnerEmail());
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    void updatesVehicleWhenRequesterIsOwner() {
        Vehicle existing = vehicle("owner@example.com");
        when(vehicleRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vehicle result = vehicleService.updateVehicle(
                7L,
                request("Honda", "Civic", "Sedan", "60.00"),
                "owner@example.com"
        );

        assertEquals("Honda", result.getMake());
        assertEquals("Civic", result.getModel());
        assertEquals(new BigDecimal("60.00"), result.getDailyRate());
        verify(vehicleRepository).save(existing);
    }

    @Test
    void rejectsUpdateWhenRequesterIsNotOwner() {
        Vehicle existing = vehicle("owner@example.com");
        when(vehicleRepository.findById(7L)).thenReturn(Optional.of(existing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> vehicleService.updateVehicle(
                        7L,
                        request("Honda", "Civic", "Sedan", "60.00"),
                        "other@example.com"
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void deletesVehicleWhenRequesterIsOwner() {
        Vehicle existing = vehicle("owner@example.com");
        when(vehicleRepository.findById(7L)).thenReturn(Optional.of(existing));

        vehicleService.deleteVehicle(7L, "owner@example.com");

        verify(vehicleRepository).delete(existing);
    }

    @Test
    void rejectsDeleteWhenRequesterIsNotOwner() {
        Vehicle existing = vehicle("owner@example.com");
        when(vehicleRepository.findById(7L)).thenReturn(Optional.of(existing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> vehicleService.deleteVehicle(7L, "other@example.com")
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(vehicleRepository, never()).delete(any(Vehicle.class));
    }

    @Test
    void returnsNotFoundWhenVehicleDoesNotExist() {
        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> vehicleService.getVehicleById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private VehicleRequest request(
            String make,
            String model,
            String type,
            String rate
    ) {
        VehicleRequest request = new VehicleRequest();
        request.setMake(make);
        request.setModel(model);
        request.setYear(2024);
        request.setVehicleType(type);
        request.setDailyRate(new BigDecimal(rate));
        return request;
    }

    private Vehicle vehicle(String ownerEmail) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(7L);
        vehicle.setMake("Toyota");
        vehicle.setModel("Camry");
        vehicle.setYear(2024);
        vehicle.setVehicleType("Sedan");
        vehicle.setDailyRate(new BigDecimal("55.00"));
        vehicle.setOwnerEmail(ownerEmail);
        return vehicle;
    }
}