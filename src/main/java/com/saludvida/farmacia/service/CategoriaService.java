package com.saludvida.farmacia.service;

import com.saludvida.farmacia.exception.BusinessException;
import com.saludvida.farmacia.model.Categoria;
import com.saludvida.farmacia.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public List<Categoria> listarActivas() {
        return categoriaRepository.findAll().stream()
                .filter(Categoria::isActivo)
                .toList();
    }

    public Categoria buscarPorCodigo(String codigo) {
        return categoriaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new BusinessException("No se encontró la categoría con código: " + codigo));
    }

    public Categoria crear(Categoria categoria) {
        String codigoLimpio = categoria.getCodigo().trim().toUpperCase();
        if (categoriaRepository.findByCodigo(codigoLimpio).isPresent()) {
            throw new BusinessException("Ya existe una categoría con el código: " + codigoLimpio);
        }
        categoria.setCodigo(codigoLimpio);
        categoria.setNombre(categoria.getNombre().trim());
        categoria.setDescripcion(categoria.getDescripcion().trim());
        categoria.setActivo(true);
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(String codigo, Categoria datosActualizados) {
        Categoria existente = buscarPorCodigo(codigo);
        existente.setNombre(datosActualizados.getNombre().trim());
        existente.setDescripcion(datosActualizados.getDescripcion().trim());
        existente.setActivo(datosActualizados.isActivo());
        return categoriaRepository.save(existente);
    }

    public Categoria cambiarEstado(String codigo, boolean activo) {
        Categoria existente = buscarPorCodigo(codigo);
        existente.setActivo(activo);
        return categoriaRepository.save(existente);
    }
}