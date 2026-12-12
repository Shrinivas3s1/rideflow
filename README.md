# RideFlow AutoService

## Services and startup order

Start these applications in IntelliJ, waiting for each to finish starting before launching the next:

1. Service Registry — port 8761
2. Auth Service — port 8080
3. Vehicle Service — port 8081
4. Booking Service — port 8082
5. API Gateway — port 8083

## Health checks

- Service Registry: http://localhost:8761/actuator/health
- Auth Service: http://localhost:8080/actuator/health
- Vehicle Service: http://localhost:8081/actuator/health
- Booking Service: http://localhost:8082/actuator/health
- API Gateway: http://localhost:8083/actuator/health

Some services may require a valid JWT when requesting their health endpoint.

## Configuration

Set required secrets in each IntelliJ Run Configuration under **Environment variables**. Never commit real secrets. See `.env.example` for the variable names.
