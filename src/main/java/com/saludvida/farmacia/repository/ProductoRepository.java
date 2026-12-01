package com.saludvida.farmacia.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.saludvida.farmacia.model.Producto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductoRepository extends JsonFileRepository<Producto> {

    public ProductoRepository(@Value("${app.storage.dir:data}") String storageDir) {
        super(storageDir, "productos.json", new TypeReference<List<Producto>>() {});
    }

    public Optional<Producto> findByCodigo(String codigo) {
        return findAll().stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(codigo))
                .findFirst();
    }

    public Producto save(Producto producto) {
        List<Producto> lista = findAll();
        lista.removeIf(p -> p.getCodigo().equalsIgnoreCase(producto.getCodigo()));
        lista.add(producto);
        saveAll(lista);
        return producto;
    }
}