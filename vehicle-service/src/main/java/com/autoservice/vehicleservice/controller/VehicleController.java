package com.autoservice.vehicleservice.controller;

import com.autoservice.vehicleservice.dto.VehicleRequest;
import com.autoservice.vehicleservice.entity.Vehicle;
import com.autoservice.vehicleservice.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle createVehicle(
            @Valid @RequestBody VehicleRequest request,
            Authentication authentication
    ) {
        String ownerEmail = authentication.getName();
        return vehicleService.createVehicle(request, ownerEmail);
    }

    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @GetMapping("/{id}")
    public Vehicle getVehicleById(@PathVariable Long id) {
        return vehicleService.getVehicleById(id);
    }

    @PutMapping("/{id}")
    public Vehicle updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request,
            Authentication authentication
    ) {
        String ownerEmail = authentication.getName();
        return vehicleService.updateVehicle(id, request, ownerEmail);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicle(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String ownerEmail = authentication.getName();
        vehicleService.deleteVehicle(id, ownerEmail);
    }
}