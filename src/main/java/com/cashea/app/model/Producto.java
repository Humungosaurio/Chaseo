package com.cashea.app.model;
import java.math.BigDecimal;
public class Producto {
    private Long id;
    private String nombre;
    private String categoria;
    private BigDecimal precio;
    private Integer maxCuotas;
    private String imagenUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getMaxCuotas() { return maxCuotas; }
    public void setMaxCuotas(Integer maxCuotas) { this.maxCuotas = maxCuotas; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
