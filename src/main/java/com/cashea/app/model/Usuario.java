package com.cashea.app.model;
import java.math.BigDecimal;
public class Usuario {
    private Long id;
    private String nombre;
    private String email;
    private BigDecimal lineaCredito;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public BigDecimal getLineaCredito() { return lineaCredito; }
    public void setLineaCredito(BigDecimal lineaCredito) { this.lineaCredito = lineaCredito; }
}
