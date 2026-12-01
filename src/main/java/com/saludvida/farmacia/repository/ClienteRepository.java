package com.saludvida.farmacia.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.saludvida.farmacia.model.Cliente;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ClienteRepository extends JsonFileRepository<Cliente> {

    public ClienteRepository(@Value("${app.storage.dir:data}") String storageDir) {
        super(storageDir, "clientes.json", new TypeReference<List<Cliente>>() {});
    }

    public Optional<Cliente> findByIdentificacion(String identificacion) {
        return findAll().stream()
                .filter(c -> c.getIdentificacion().equalsIgnoreCase(identificacion))
                .findFirst();
    }

    public Cliente save(Cliente cliente) {
        List<Cliente> lista = findAll();
        lista.removeIf(c -> c.getIdentificacion().equalsIgnoreCase(cliente.getIdentificacion()));
        lista.add(cliente);
        saveAll(lista);
        return cliente;
    }
}