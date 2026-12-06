package co.edu.univalle.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Patrón API Gateway: el frontend solo conoce esta puerta de entrada (puerto 8090).
 * Las rutas /api/** se reparten a cada microservicio (ver application.yml).
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
