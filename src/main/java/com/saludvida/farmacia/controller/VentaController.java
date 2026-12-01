package com.saludvida.farmacia.controller;

import com.saludvida.farmacia.dto.VentaRequest;
import com.saludvida.farmacia.model.Venta;
import com.saludvida.farmacia.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping
    public List<Venta> listar() {
        return ventaService.listarTodas();
    }

    @GetMapping("/{numeroVenta}")
    public Venta obtener(@PathVariable Integer numeroVenta) {
        return ventaService.buscarPorNumero(numeroVenta);
    }

    @PostMapping
    public ResponseEntity<Venta> registrar(@Valid @RequestBody VentaRequest request) {
        Venta ventaCreada = ventaService.registrarVenta(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaCreada);
    }
}