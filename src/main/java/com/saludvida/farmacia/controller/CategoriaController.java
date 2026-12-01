package com.saludvida.farmacia.controller;

import com.saludvida.farmacia.model.Categoria;
import com.saludvida.farmacia.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<Categoria> listar(@RequestParam(defaultValue = "false") boolean soloActivas) {
        return soloActivas ? categoriaService.listarActivas() : categoriaService.listarTodas();
    }

    @GetMapping("/{codigo}")
    public Categoria obtener(@PathVariable String codigo) {
        return categoriaService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(categoria));
    }

    @PutMapping("/{codigo}")
    public Categoria actualizar(@PathVariable String codigo, @Valid @RequestBody Categoria categoria) {
        return categoriaService.actualizar(codigo, categoria);
    }

    @PatchMapping("/{codigo}/estado")
    public Categoria cambiarEstado(@PathVariable String codigo, @RequestParam boolean activo) {
        return categoriaService.cambiarEstado(codigo, activo);
    }
}