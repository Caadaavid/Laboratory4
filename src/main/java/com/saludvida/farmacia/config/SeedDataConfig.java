package com.saludvida.farmacia.config;

import com.saludvida.farmacia.model.Categoria;
import com.saludvida.farmacia.model.Cliente;
import com.saludvida.farmacia.model.Producto;
import com.saludvida.farmacia.repository.CategoriaRepository;
import com.saludvida.farmacia.repository.ClienteRepository;
import com.saludvida.farmacia.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner cargarDatosIniciales(CategoriaRepository categoriaRepo,
                                           ProductoRepository productoRepo,
                                           ClienteRepository clienteRepo) {
        return args -> {
            if (categoriaRepo.findAll().isEmpty()) {
                categoriaRepo.saveAll(List.of(
                        new Categoria("CAT-01", "Medicamentos", "Fármacos de venta libre y bajo fórmula médica", true),
                        new Categoria("CAT-02", "Cuidado personal", "Artículos para el cuidado diario de la piel y el cuerpo", true),
                        new Categoria("CAT-03", "Higiene", "Productos de limpieza y desinfección personal", true),
                        new Categoria("CAT-04", "Primeros auxilios", "Insumos básicos para curaciones y emergencias", true),
                        new Categoria("CAT-05", "Vitaminas", "Suplementos vitamínicos y nutricionales", true)
                ));
            }

            if (productoRepo.findAll().isEmpty()) {
                productoRepo.saveAll(List.of(
                        new Producto("PROD-001", "Vitamina C", "CAT-05", "Vitaminas",
                                new BigDecimal("15000"), 30, LocalDate.now().plusMonths(10), true),
                        new Producto("PROD-002", "Jabón antibacterial", "CAT-03", "Higiene",
                                new BigDecimal("8000"), 25, LocalDate.now().plusMonths(12), true),
                        new Producto("PROD-003", "Acetaminofén 500mg", "CAT-01", "Medicamentos",
                                new BigDecimal("4500"), 50, LocalDate.now().plusMonths(8), true),
                        new Producto("PROD-004", "Alcohol antiséptico 350ml", "CAT-04", "Primeros auxilios",
                                new BigDecimal("6200"), 15, LocalDate.now().plusMonths(14), true),
                        new Producto("PROD-005", "Lote prueba vencido", "CAT-01", "Medicamentos",
                                new BigDecimal("10000"), 5, LocalDate.now().minusDays(10), true)
                ));
            }

            if (clienteRepo.findAll().isEmpty()) {
                clienteRepo.saveAll(List.of(
                        new Cliente("1001234567", "Laura Gómez", "3104567890", "laura.gomez@correo.com", true),
                        new Cliente("1009876543", "Carlos Restrepo", "3209876543", "carlos.restrepo@correo.com", true)
                ));
            }
        };
    }
}