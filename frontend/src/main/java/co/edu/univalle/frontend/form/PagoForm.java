package co.edu.univalle.frontend.form;

import java.math.BigDecimal;

public class PagoForm {

    private Long reservaId;
    private BigDecimal valor;
    private String metodo;

    public Long getReservaId() { return reservaId; }
    public void setReservaId(Long reservaId) { this.reservaId = reservaId; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }
}
