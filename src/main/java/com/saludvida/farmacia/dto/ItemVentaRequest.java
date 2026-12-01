package com.saludvida.farmacia.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ItemVentaRequest {

    @NotBlank(message = "El código del producto es obligatorio")
    private String productoCodigo;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser entera y mayor que cero")
    private Integer cantidad;

    public ItemVentaRequest() {}

    public ItemVentaRequest(String productoCodigo, Integer cantidad) {
        this.productoCodigo = productoCodigo;
        this.cantidad = cantidad;
    }

    public String getProductoCodigo() { return productoCodigo; }
    public void setProductoCodigo(String productoCodigo) { this.productoCodigo = productoCodigo; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}