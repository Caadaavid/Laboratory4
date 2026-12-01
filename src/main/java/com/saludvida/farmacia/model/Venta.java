package com.saludvida.farmacia.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Venta {

    // Inicia en 1000 e incrementa de 10 en 10 (1000, 1010, 1020...)
    private Integer numeroVenta;
    private String clienteIdentificacion;
    private String clienteNombre;
    private LocalDate fecha;
    private List<DetalleVenta> detalles = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;

    public Venta() {}

    public Venta(Integer numeroVenta, String clienteIdentificacion, String clienteNombre,
                 LocalDate fecha, List<DetalleVenta> detalles) {
        this.numeroVenta = numeroVenta;
        this.clienteIdentificacion = clienteIdentificacion;
        this.clienteNombre = clienteNombre;
        this.fecha = fecha;
        this.detalles = detalles != null ? detalles : new ArrayList<>();
        recalcularTotal();
    }

    public void recalcularTotal() {
        this.total = this.detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Integer getNumeroVenta() { return numeroVenta; }
    public void setNumeroVenta(Integer numeroVenta) { this.numeroVenta = numeroVenta; }

    public String getClienteIdentificacion() { return clienteIdentificacion; }
    public void setClienteIdentificacion(String clienteIdentificacion) { this.clienteIdentificacion = clienteIdentificacion; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
        recalcularTotal();
    }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}