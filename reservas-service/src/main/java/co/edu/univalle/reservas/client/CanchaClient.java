package co.edu.univalle.reservas.client;

import co.edu.univalle.reservas.exception.RecursoNoEncontradoException;
import co.edu.univalle.reservas.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Comunicación entre microservicios: reservas-service le pregunta a
 * canchas-service el precio por hora y si la cancha está activa.
 */
@Component
public class CanchaClient {

    private final RestClient restClient;

    public CanchaClient(@Value("${canchas.url}") String canchasUrl) {
        this.restClient = RestClient.create(canchasUrl);
    }

    public CanchaInfo obtener(Long canchaId) {
        try {
            return restClient.get()
                    .uri("/canchas/{id}", canchaId)
                    .retrieve()
                    .body(CanchaInfo.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("No existe la cancha con id " + canchaId);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException(
                    "El servicio de canchas no está disponible. Intenta de nuevo en unos segundos.");
        }
    }
}
