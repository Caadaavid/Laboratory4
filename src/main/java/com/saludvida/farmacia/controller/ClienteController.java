package com.saludvida.farmacia.controller;

import com.saludvida.farmacia.model.Cliente;
import com.saludvida.farmacia.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<Cliente> listar(@RequestParam(defaultValue = "false") boolean soloActivos) {
        return soloActivos ? clienteService.listarActivos() : clienteService.listarTodos();
    }

    @GetMapping("/{identificacion}")
    public Cliente obtener(@PathVariable String identificacion) {
        return clienteService.buscarPorIdentificacion(identificacion);
    }

    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody Cliente cliente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(cliente));
    }

    @PutMapping("/{identificacion}")
    public Cliente actualizar(@PathVariable String identificacion, @Valid @RequestBody Cliente cliente) {
        return clienteService.actualizar(identificacion, cliente);
    }

    @PatchMapping("/{identificacion}/estado")
    public Cliente cambiarEstado(@PathVariable String identificacion, @RequestParam boolean activo) {
        return clienteService.cambiarEstado(identificacion, activo);
    }
}