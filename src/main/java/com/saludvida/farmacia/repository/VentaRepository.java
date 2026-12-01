package com.saludvida.farmacia.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.saludvida.farmacia.model.Venta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class VentaRepository extends JsonFileRepository<Venta> {

    public VentaRepository(@Value("${app.storage.dir:data}") String storageDir) {
        super(storageDir, "ventas.json", new TypeReference<List<Venta>>() {});
    }

    public Optional<Venta> findByNumeroVenta(Integer numeroVenta) {
        return findAll().stream()
                .filter(v -> v.getNumeroVenta().equals(numeroVenta))
                .findFirst();
    }

    public synchronized Integer generarSiguienteNumeroVenta() {
        var maxActual = findAll().stream()
                .mapToInt(Venta::getNumeroVenta)
                .max();
        return maxActual.isPresent() ? maxActual.getAsInt() + 10 : 1000;
    }

    public synchronized Venta save(Venta venta) {
        List<Venta> lista = findAll();
        if (venta.getNumeroVenta() == null) {
            venta.setNumeroVenta(generarSiguienteNumeroVenta());
        } else {
            lista.removeIf(v -> v.getNumeroVenta().equals(venta.getNumeroVenta()));
        }
        lista.add(venta);
        saveAll(lista);
        return venta;
    }
}