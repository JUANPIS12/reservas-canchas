package co.edu.univalle.frontend.api;

import co.edu.univalle.frontend.model.Cancha;
import co.edu.univalle.frontend.model.Pago;
import co.edu.univalle.frontend.model.Reserva;
import co.edu.univalle.frontend.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Único punto de contacto del frontend con el backend: todas las llamadas
 * van al API Gateway (/api/**), nunca directo a un microservicio.
 */
@Component
public class ApiClient {

    private final RestClient rest;

    public ApiClient(@Value("${gateway.url}") String gatewayUrl) {
        this.rest = RestClient.create(gatewayUrl);
    }

    // ---------------- Usuarios ----------------
    public List<Usuario> usuarios() {
        return llamar(() -> rest.get().uri("/api/usuarios").retrieve()
                .body(new ParameterizedTypeReference<List<Usuario>>() { }));
    }

    public Usuario usuario(Long id) {
        return llamar(() -> rest.get().uri("/api/usuarios/{id}", id).retrieve().body(Usuario.class));
    }

    public Usuario crearUsuario(Map<String, Object> datos) {
        return llamar(() -> enviar(rest.post().uri("/api/usuarios"), datos).body(Usuario.class));
    }

    public Usuario actualizarUsuario(Long id, Map<String, Object> datos) {
        return llamar(() -> enviar(rest.put().uri("/api/usuarios/{id}", id), datos).body(Usuario.class));
    }

    public void eliminarUsuario(Long id) {
        borrar("/api/usuarios/{id}", id);
    }

    public Usuario login(String email, String password) {
        return llamar(() -> enviar(rest.post().uri("/api/usuarios/login"),
                Map.of("email", email == null ? "" : email, "password", password == null ? "" : password))
                .body(Usuario.class));
    }

    // ---------------- Canchas ----------------
    public List<Cancha> canchas(Boolean activa) {
        return llamar(() -> rest.get()
                .uri(u -> {
                    u.path("/api/canchas");
                    if (activa != null) {
                        u.queryParam("activa", activa);
                    }
                    return u.build();
                })
                .retrieve().body(new ParameterizedTypeReference<List<Cancha>>() { }));
    }

    public Cancha cancha(Long id) {
        return llamar(() -> rest.get().uri("/api/canchas/{id}", id).retrieve().body(Cancha.class));
    }

    public Cancha crearCancha(Map<String, Object> datos) {
        return llamar(() -> enviar(rest.post().uri("/api/canchas"), datos).body(Cancha.class));
    }

    public Cancha actualizarCancha(Long id, Map<String, Object> datos) {
        return llamar(() -> enviar(rest.put().uri("/api/canchas/{id}", id), datos).body(Cancha.class));
    }

    public void eliminarCancha(Long id) {
        borrar("/api/canchas/{id}", id);
    }

    // ---------------- Reservas ----------------
    public List<Reserva> reservas(Long usuarioId) {
        return llamar(() -> rest.get()
                .uri(u -> {
                    u.path("/api/reservas");
                    if (usuarioId != null) {
                        u.queryParam("usuarioId", usuarioId);
                    }
                    return u.build();
                })
                .retrieve().body(new ParameterizedTypeReference<List<Reserva>>() { }));
    }

    public Reserva reserva(Long id) {
        return llamar(() -> rest.get().uri("/api/reservas/{id}", id).retrieve().body(Reserva.class));
    }

    public Reserva crearReserva(Map<String, Object> datos) {
        return llamar(() -> enviar(rest.post().uri("/api/reservas"), datos).body(Reserva.class));
    }

    public Reserva actualizarReserva(Long id, Map<String, Object> datos) {
        return llamar(() -> enviar(rest.put().uri("/api/reservas/{id}", id), datos).body(Reserva.class));
    }

    public void eliminarReserva(Long id) {
        borrar("/api/reservas/{id}", id);
    }

    // ---------------- Pagos ----------------
    public List<Pago> pagos() {
        return llamar(() -> rest.get().uri("/api/pagos").retrieve()
                .body(new ParameterizedTypeReference<List<Pago>>() { }));
    }

    public Pago crearPago(Map<String, Object> datos) {
        return llamar(() -> enviar(rest.post().uri("/api/pagos"), datos).body(Pago.class));
    }

    public void eliminarPago(Long id) {
        borrar("/api/pagos/{id}", id);
    }

    // ---------------- Utilidades ----------------
    private RestClient.ResponseSpec enviar(RestClient.RequestBodySpec spec, Map<String, Object> datos) {
        return spec.contentType(MediaType.APPLICATION_JSON).body(datos).retrieve();
    }

    private void borrar(String uri, Long id) {
        llamar(() -> rest.delete().uri(uri, id).retrieve().toBodilessEntity());
    }

    /** Ejecuta la llamada y convierte los errores HTTP en ApiException con el mensaje del servicio. */
    private <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException e) {
            ApiError error = null;
            try {
                error = e.getResponseBodyAs(ApiError.class);
            } catch (RuntimeException ignorada) {
                // el cuerpo no tenía el formato ErrorResponse
            }
            String mensaje = (error != null && error.getMensaje() != null)
                    ? error.getMensaje()
                    : "El servidor respondió con el código " + e.getStatusCode().value();
            List<String> detalles = new ArrayList<>();
            if (error != null && error.getErrores() != null) {
                detalles.addAll(error.getErrores().values());
            }
            throw new ApiException(e.getStatusCode().value(), mensaje, detalles);
        } catch (ResourceAccessException e) {
            throw new ApiException(503,
                    "No se pudo conectar con el API Gateway. Verifica que los servicios estén corriendo.", List.of());
        }
    }
}
