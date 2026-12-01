package com.saludvida.farmacia.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Producto {

    @NotBlank(message = "El código del producto es obligatorio")
    private String codigo;

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    @NotBlank(message = "Debe asociar una categoría al producto")
    private String categoriaCodigo;

    // Campo auxiliar para mostrar el nombre de la categoría sin hacer cruces extra en frontend
    private String categoriaNombre;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    private BigDecimal precio;

    @NotNull(message = "La cantidad disponible es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    private Integer cantidadDisponible;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    private LocalDate fechaVencimiento;

    // Estado lógico: true = ACTIVO, false = INACTIVO
    private boolean activo = true;

    public Producto() {}

    public Producto(String codigo, String nombre, String categoriaCodigo, String categoriaNombre,
                    BigDecimal precio, Integer cantidadDisponible, LocalDate fechaVencimiento, boolean activo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoriaCodigo = categoriaCodigo;
        this.categoriaNombre = categoriaNombre;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
        this.fechaVencimiento = fechaVencimiento;
        this.activo = activo;
    }

    public boolean estaVencido(LocalDate fechaReferencia) {
        return fechaVencimiento != null && fechaVencimiento.isBefore(fechaReferencia);
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoriaCodigo() { return categoriaCodigo; }
    public void setCategoriaCodigo(String categoriaCodigo) { this.categoriaCodigo = categoriaCodigo; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public Integer getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(Integer cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}