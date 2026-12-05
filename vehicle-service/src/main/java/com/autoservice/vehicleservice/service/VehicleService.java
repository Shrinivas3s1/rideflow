package com.autoservice.vehicleservice.service;

import com.autoservice.vehicleservice.dto.VehicleRequest;
import com.autoservice.vehicleservice.entity.Vehicle;
import com.autoservice.vehicleservice.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle createVehicle(VehicleRequest request, String ownerEmail) {
        Vehicle vehicle = new Vehicle();
        copyRequestToVehicle(request, vehicle);
        vehicle.setOwnerEmail(ownerEmail);
        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Vehicle getVehicleById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found with id: " + id
                ));
    }

    public Vehicle updateVehicle(
            Long id,
            VehicleRequest request,
            String ownerEmail
    ) {
        Vehicle vehicle = getVehicleById(id);
        verifyOwner(vehicle, ownerEmail);
        copyRequestToVehicle(request, vehicle);
        return vehicleRepository.save(vehicle);
    }

    public void deleteVehicle(Long id, String ownerEmail) {
        Vehicle vehicle = getVehicleById(id);
        verifyOwner(vehicle, ownerEmail);
        vehicleRepository.delete(vehicle);
    }

    private void verifyOwner(Vehicle vehicle, String requesterEmail) {
        if (!requesterEmail.equals(vehicle.getOwnerEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to modify this vehicle"
            );
        }
    }

    private void copyRequestToVehicle(VehicleRequest request, Vehicle vehicle) {
        vehicle.setMake(request.getMake());
        vehicle.setModel(request.getModel());
        vehicle.setYear(request.getYear());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setDailyRate(request.getDailyRate());
    }
}