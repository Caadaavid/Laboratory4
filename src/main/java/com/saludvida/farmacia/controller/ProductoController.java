package com.saludvida.farmacia.controller;

import com.saludvida.farmacia.model.Producto;
import com.saludvida.farmacia.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<Producto> listar(@RequestParam(defaultValue = "false") boolean soloActivos) {
        return soloActivos ? productoService.listarActivos() : productoService.listarTodos();
    }

    @GetMapping("/{codigo}")
    public Producto obtener(@PathVariable String codigo) {
        return productoService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(producto));
    }

    @PutMapping("/{codigo}")
    public Producto actualizar(@PathVariable String codigo, @Valid @RequestBody Producto producto) {
        return productoService.actualizar(codigo, producto);
    }

    @PatchMapping("/{codigo}/estado")
    public Producto cambiarEstado(@PathVariable String codigo, @RequestParam boolean activo) {
        return productoService.cambiarEstado(codigo, activo);
    }
}