package com.saludvida.farmacia.service;

import com.saludvida.farmacia.dto.ItemVentaRequest;
import com.saludvida.farmacia.dto.VentaRequest;
import com.saludvida.farmacia.exception.BusinessException;
import com.saludvida.farmacia.model.Cliente;
import com.saludvida.farmacia.model.DetalleVenta;
import com.saludvida.farmacia.model.Producto;
import com.saludvida.farmacia.model.Venta;
import com.saludvida.farmacia.repository.ClienteRepository;
import com.saludvida.farmacia.repository.ProductoRepository;
import com.saludvida.farmacia.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;

    public VentaService(VentaRepository ventaRepository,
                        ProductoRepository productoRepository,
                        ClienteRepository clienteRepository) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
    }

    public List<Venta> listarTodas() {
        List<Venta> ventas = ventaRepository.findAll();
        ventas.sort(Comparator.comparing(Venta::getNumeroVenta).reversed());
        return ventas;
    }

    public Venta buscarPorNumero(Integer numeroVenta) {
        return ventaRepository.findByNumeroVenta(numeroVenta)
                .orElseThrow(() -> new BusinessException("No se encontró la venta #" + numeroVenta));
    }

    public synchronized Venta registrarVenta(VentaRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("Cada venta debe contener por lo menos un producto.");
        }

        // 1. Validar cliente activo
        Cliente cliente = clienteRepository.findByIdentificacion(request.getClienteIdentificacion().trim())
                .orElseThrow(() -> new BusinessException("El cliente seleccionado no existe."));
        if (!cliente.isActivo()) {
            throw new BusinessException("El cliente '" + cliente.getNombre() + "' está inactivo.");
        }

        LocalDate fechaVenta = (request.getFecha() != null) ? request.getFecha() : LocalDate.now();

        // 2. Consolidar cantidades por código de producto (por si enviaron líneas repetidas)
        Map<String, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (ItemVentaRequest item : request.getItems()) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new BusinessException("Las cantidades deben ser enteras y mayores que cero.");
            }
            String codigo = item.getProductoCodigo().trim().toUpperCase();
            cantidadesPorProducto.merge(codigo, item.getCantidad(), Integer::sum);
        }

        // 3. Fase de validación completa (todo en memoria antes de tocar archivos)
        List<Producto> todosLosProductos = productoRepository.findAll();
        Map<String, Producto> mapaProductos = new HashMap<>();
        for (Producto p : todosLosProductos) {
            mapaProductos.put(p.getCodigo().toUpperCase(), p);
        }

        List<DetalleVenta> detalles = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : cantidadesPorProducto.entrySet()) {
            String codigo = entry.getKey();
            int cantidadSolicitada = entry.getValue();

            Producto producto = mapaProductos.get(codigo);
            if (producto == null) {
                throw new BusinessException("El producto con código '" + codigo + "' no existe.");
            }
            if (!producto.isActivo()) {
                throw new BusinessException("El producto '" + producto.getNombre() + "' está inactivo y no se puede vender.");
            }
            if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("El producto '" + producto.getNombre() + "' tiene un precio inválido.");
            }
            if (producto.estaVencido(fechaVenta)) {
                throw new BusinessException("No se puede vender '" + producto.getNombre()
                        + "' porque venció el " + producto.getFechaVencimiento() + ".");
            }
            if (producto.getCantidadDisponible() < cantidadSolicitada) {
                throw new BusinessException("Inventario insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getCantidadDisponible()
                        + ", solicitado: " + cantidadSolicitada + ".");
            }

            // Descontar en la copia en memoria
            producto.setCantidadDisponible(producto.getCantidadDisponible() - cantidadSolicitada);

            // Crear detalle calculando subtotal en servidor
            detalles.add(new DetalleVenta(
                    producto.getCodigo(),
                    producto.getNombre(),
                    cantidadSolicitada,
                    producto.getPrecio()
            ));
        }

        // 4. Fase de confirmación atómica (todas las reglas pasaron)
        Integer numeroVenta = ventaRepository.generarSiguienteNumeroVenta();
        Venta nuevaVenta = new Venta(
                numeroVenta,
                cliente.getIdentificacion(),
                cliente.getNombre(),
                fechaVenta,
                detalles
        );

        productoRepository.saveAll(todosLosProductos);
        return ventaRepository.save(nuevaVenta);
    }
}