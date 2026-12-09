package com.autoservice.booking_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class VehicleClient {

    private static final Logger log =
            LoggerFactory.getLogger(VehicleClient.class);

    private final RestClient restClient;

    public VehicleClient(
            @LoadBalanced RestClient.Builder loadBalancedRestClientBuilder
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl("http://vehicle-service")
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
            log.error(
                    "Vehicle Service call failed for vehicleId={}",
                    vehicleId,
                    exception
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Vehicle Service is unavailable"
            );
        }
    }
}