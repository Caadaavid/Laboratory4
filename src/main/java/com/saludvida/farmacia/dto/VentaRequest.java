package com.saludvida.farmacia.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;
import java.util.List;

public class VentaRequest {

    @NotBlank(message = "Debe seleccionar un cliente para la venta")
    private String clienteIdentificacion;

    // Si el frontend no envía fecha, el servidor asigna LocalDate.now()
    private LocalDate fecha;

    @NotEmpty(message = "La venta debe contener por lo menos un producto")
    @Valid
    private List<ItemVentaRequest> items;

    public VentaRequest() {}

    public String getClienteIdentificacion() { return clienteIdentificacion; }
    public void setClienteIdentificacion(String clienteIdentificacion) { this.clienteIdentificacion = clienteIdentificacion; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public List<ItemVentaRequest> getItems() { return items; }
    public void setItems(List<ItemVentaRequest> items) { this.items = items; }
}