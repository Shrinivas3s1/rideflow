package com.autoservice.booking_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class VehicleClient {

    private final RestClient restClient;

    public VehicleClient(
            @Value("${services.vehicle.base-url}") String vehicleServiceBaseUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(vehicleServiceBaseUrl)
                .build();
    }

    public void verifyVehicleExists(Long vehicleId) {
        try {
            restClient.get()
                    .uri("/api/v1/vehicles/{id}", vehicleId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Vehicle not found with id: " + vehicleId
            );

        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Vehicle Service is unavailable"
            );
        }
    }
}