package co.edu.univalle.frontend.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

/** Cuerpo de error que devuelven los microservicios (ErrorResponse). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiError {

    private int status;
    private String mensaje;
    private Map<String, String> errores;

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Map<String, String> getErrores() { return errores; }
    public void setErrores(Map<String, String> errores) { this.errores = errores; }
}
