package com.saludvida.farmacia.service;

import com.saludvida.farmacia.exception.BusinessException;
import com.saludvida.farmacia.model.Categoria;
import com.saludvida.farmacia.model.Producto;
import com.saludvida.farmacia.repository.CategoriaRepository;
import com.saludvida.farmacia.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> listarActivos() {
        return productoRepository.findAll().stream()
                .filter(Producto::isActivo)
                .toList();
    }

    public Producto buscarPorCodigo(String codigo) {
        return productoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new BusinessException("No se encontró el producto con código: " + codigo));
    }

    public Producto crear(Producto producto) {
        String codigoLimpio = producto.getCodigo().trim().toUpperCase();
        if (productoRepository.findByCodigo(codigoLimpio).isPresent()) {
            throw new BusinessException("Ya existe un producto con el código: " + codigoLimpio);
        }
        validarReglasProducto(producto);

        Categoria categoria = obtenerCategoriaValida(producto.getCategoriaCodigo());
        producto.setCodigo(codigoLimpio);
        producto.setNombre(producto.getNombre().trim());
        producto.setCategoriaCodigo(categoria.getCodigo());
        producto.setCategoriaNombre(categoria.getNombre());
        producto.setActivo(true);

        return productoRepository.save(producto);
    }

    public Producto actualizar(String codigo, Producto datosActualizados) {
        Producto existente = buscarPorCodigo(codigo);
        validarReglasProducto(datosActualizados);

        Categoria categoria = obtenerCategoriaValida(datosActualizados.getCategoriaCodigo());
        existente.setNombre(datosActualizados.getNombre().trim());
        existente.setCategoriaCodigo(categoria.getCodigo());
        existente.setCategoriaNombre(categoria.getNombre());
        existente.setPrecio(datosActualizados.getPrecio());
        existente.setCantidadDisponible(datosActualizados.getCantidadDisponible());
        existente.setFechaVencimiento(datosActualizados.getFechaVencimiento());
        existente.setActivo(datosActualizados.isActivo());

        return productoRepository.save(existente);
    }

    public Producto cambiarEstado(String codigo, boolean activo) {
        Producto existente = buscarPorCodigo(codigo);
        existente.setActivo(activo);
        return productoRepository.save(existente);
    }

    private void validarReglasProducto(Producto producto) {
        if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El precio del producto debe ser mayor que cero.");
        }
        if (producto.getCantidadDisponible() == null || producto.getCantidadDisponible() < 0) {
            throw new BusinessException("La cantidad disponible no puede ser negativa.");
        }
        if (producto.getFechaVencimiento() == null) {
            throw new BusinessException("La fecha de vencimiento es obligatoria.");
        }
    }

    private Categoria obtenerCategoriaValida(String categoriaCodigo) {
        Categoria categoria = categoriaRepository.findByCodigo(categoriaCodigo)
                .orElseThrow(() -> new BusinessException("La categoría seleccionada no existe: " + categoriaCodigo));
        if (!categoria.isActivo()) {
            throw new BusinessException("La categoría '" + categoria.getNombre() + "' está inactiva.");
        }
        return categoria;
    }
}