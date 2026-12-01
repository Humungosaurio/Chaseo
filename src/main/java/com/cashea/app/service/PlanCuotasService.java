package com.cashea.app.service;

import com.cashea.app.dto.CrearOrdenRequest;
import com.cashea.app.model.*;
import com.cashea.app.repository.CasheaSqliteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class PlanCuotasService {

    private final CasheaSqliteRepository repo;

    public PlanCuotasService(CasheaSqliteRepository repo) {
        this.repo = repo;
    }

    public List<Producto> listarProductos() {
        return repo.listarProductos();
    }

    public Usuario obtenerUsuario(Long usuarioId) {
        return repo.buscarUsuarioPorId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    public List<Orden> listarOrdenesPorUsuario(Long usuarioId) {
        return repo.listarOrdenesPorUsuario(usuarioId);
    }

    @Transactional
    public Orden crearOrden(CrearOrdenRequest req) {
        Usuario usuario = obtenerUsuario(req.usuarioId());
        Producto producto = repo.buscarProductoPorId(req.productoId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        int nCuotas = (req.cantidadCuotas() == null || req.cantidadCuotas() < 1)
                ? 3 : Math.min(req.cantidadCuotas(), producto.getMaxCuotas());

        BigDecimal pctInicial = (req.porcentajeInicial() == null)
                ? new BigDecimal("0.40") : req.porcentajeInicial();

        BigDecimal total = producto.getPrecio();
        BigDecimal inicial = total.multiply(pctInicial).setScale(2, RoundingMode.HALF_UP);
        BigDecimal financiado = total.subtract(inicial);

        if (usuario.getLineaCredito().compareTo(financiado) < 0) {
            throw new IllegalStateException("Línea de crédito insuficiente para financiar este monto");
        }

        BigDecimal nuevaLinea = usuario.getLineaCredito().subtract(financiado);
        repo.actualizarLineaCredito(usuario.getId(), nuevaLinea);

        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setProducto(producto);
        orden.setMontoTotal(total);
        orden.setMontoInicial(inicial);
        orden.setCantidadCuotas(nCuotas);
        orden.setEstado(EstadoOrden.ACTIVA);

        Long ordenId = repo.insertarOrden(orden);
        orden.setId(ordenId);

        BigDecimal montoCuotaBase = financiado.divide(BigDecimal.valueOf(nCuotas), 2, RoundingMode.HALF_UP);
        BigDecimal acumulado = BigDecimal.ZERO;

        for (int i = 1; i <= nCuotas; i++) {
            Cuota cuota = new Cuota();
            cuota.setOrdenId(ordenId);
            cuota.setNumeroCuota(i);
            cuota.setFechaVencimiento(LocalDate.now().plusDays(14L * i));
            cuota.setEstado(EstadoCuota.PENDIENTE);

            if (i == nCuotas) {
                cuota.setMonto(financiado.subtract(acumulado));
            } else {
                cuota.setMonto(montoCuotaBase);
                acumulado = acumulado.add(montoCuotaBase);
            }

            repo.insertarCuota(ordenId, cuota);
        }

        return repo.buscarOrdenPorId(ordenId).orElseThrow();
    }

    @Transactional
    public Cuota pagarCuota(Long cuotaId) {
        Cuota cuota = repo.buscarCuotaPorId(cuotaId)
                .orElseThrow(() -> new IllegalArgumentException("Cuota no encontrada"));

        if (cuota.getEstado() == EstadoCuota.PAGADA) {
            return cuota;
        }

        LocalDate hoy = LocalDate.now();
        repo.marcarCuotaPagada(cuotaId, hoy);

        Orden orden = repo.buscarOrdenPorId(cuota.getOrdenId())
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada"));

        Usuario usuario = orden.getUsuario();
        repo.actualizarLineaCredito(usuario.getId(), usuario.getLineaCredito().add(cuota.getMonto()));

        List<Cuota> cuotasActualizadas = repo.listarCuotasPorOrden(orden.getId());
        boolean todasPagadas = cuotasActualizadas.stream()
                .allMatch(c -> c.getEstado() == EstadoCuota.PAGADA);

        if (todasPagadas) {
            repo.actualizarEstadoOrden(orden.getId(), EstadoOrden.COMPLETADA);
        }

        return repo.buscarCuotaPorId(cuotaId).orElseThrow();
    }
}