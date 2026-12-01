package com.cashea.app.controller;

import com.cashea.app.dto.CrearOrdenRequest;
import com.cashea.app.model.*;
import com.cashea.app.service.PlanCuotasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PlanCuotasController {

    private final PlanCuotasService service;

    public PlanCuotasController(PlanCuotasService service) {
        this.service = service;
    }

    @GetMapping("/productos")
    public List<Producto> productos() {
        return service.listarProductos();
    }

    @GetMapping("/usuarios/{id}")
    public Usuario usuario(@PathVariable Long id) {
        return service.obtenerUsuario(id);
    }

    @GetMapping("/ordenes/usuario/{usuarioId}")
    public List<Orden> ordenesUsuario(@PathVariable Long usuarioId) {
        return service.listarOrdenesPorUsuario(usuarioId);
    }

    @PostMapping("/ordenes")
    public ResponseEntity<?> crearOrden(@RequestBody CrearOrdenRequest request) {
        try {
            Orden creada = service.crearOrden(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/cuotas/{cuotaId}/pagar")
    public ResponseEntity<?> pagarCuota(@PathVariable Long cuotaId) {
        try {
            Cuota pagada = service.pagarCuota(cuotaId);
            return ResponseEntity.ok(pagada);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}