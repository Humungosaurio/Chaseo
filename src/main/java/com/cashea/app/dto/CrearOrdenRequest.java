package com.cashea.app.dto;
import java.math.BigDecimal;

public record CrearOrdenRequest(
        Long usuarioId,
        Long productoId,
        BigDecimal porcentajeInicial,
        Integer cantidadCuotas
) {}