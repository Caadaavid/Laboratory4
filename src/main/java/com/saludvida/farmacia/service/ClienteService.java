package com.saludvida.farmacia.service;

import com.saludvida.farmacia.exception.BusinessException;
import com.saludvida.farmacia.model.Cliente;
import com.saludvida.farmacia.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public List<Cliente> listarActivos() {
        return clienteRepository.findAll().stream()
                .filter(Cliente::isActivo)
                .toList();
    }

    public Cliente buscarPorIdentificacion(String identificacion) {
        return clienteRepository.findByIdentificacion(identificacion)
                .orElseThrow(() -> new BusinessException("No se encontró el cliente con identificación: " + identificacion));
    }

    public Cliente crear(Cliente cliente) {
        String idLimpia = cliente.getIdentificacion().trim();
        if (clienteRepository.findByIdentificacion(idLimpia).isPresent()) {
            throw new BusinessException("Ya existe un cliente con la identificación: " + idLimpia);
        }
        cliente.setIdentificacion(idLimpia);
        cliente.setNombre(cliente.getNombre().trim());
        cliente.setTelefono(cliente.getTelefono().trim());
        cliente.setCorreo(cliente.getCorreo().trim().toLowerCase());
        cliente.setActivo(true);
        return clienteRepository.save(cliente);
    }

    public Cliente actualizar(String identificacion, Cliente datosActualizados) {
        Cliente existente = buscarPorIdentificacion(identificacion);
        existente.setNombre(datosActualizados.getNombre().trim());
        existente.setTelefono(datosActualizados.getTelefono().trim());
        existente.setCorreo(datosActualizados.getCorreo().trim().toLowerCase());
        existente.setActivo(datosActualizados.isActivo());
        return clienteRepository.save(existente);
    }

    public Cliente cambiarEstado(String identificacion, boolean activo) {
        Cliente existente = buscarPorIdentificacion(identificacion);
        existente.setActivo(activo);
        return clienteRepository.save(existente);
    }
}