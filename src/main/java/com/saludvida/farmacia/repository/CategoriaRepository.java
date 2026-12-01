package com.saludvida.farmacia.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.saludvida.farmacia.model.Categoria;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepository extends JsonFileRepository<Categoria> {

    public CategoriaRepository(@Value("${app.storage.dir:data}") String storageDir) {
        super(storageDir, "categorias.json", new TypeReference<List<Categoria>>() {});
    }

    public Optional<Categoria> findByCodigo(String codigo) {
        return findAll().stream()
                .filter(c -> c.getCodigo().equalsIgnoreCase(codigo))
                .findFirst();
    }

    public Categoria save(Categoria categoria) {
        List<Categoria> lista = findAll();
        lista.removeIf(c -> c.getCodigo().equalsIgnoreCase(categoria.getCodigo()));
        lista.add(categoria);
        saveAll(lista);
        return categoria;
    }
}