# 💊 Sistema de Gestión y Ventas — Farmacia Salud y Vida

Aplicación web desarrollada para el **Laboratorio 4 (Práctica Final — Unidad 7: Desarrollo Web)** de la asignatura **Técnicas de Programación** (Ingeniería de Sistemas, Universidad de Antioquia).

El sistema permite administrar el catálogo maestro de **Categorías**, **Productos** (control de existencias y fechas de vencimiento) y **Clientes**, así como registrar **Ventas** con validación transaccional atómica y descuento automático de inventario.

---

## 👥 Integrantes del Equipo
* **Juan Daniel Cadavid Monsalve**
* **Juan Pablo Oquendo**

---

## 🛠️ Tecnologías Utilizadas
* **Backend:** Java 21, Spring Boot 3.4.5, Spring Web (REST / MVC), Jakarta Bean Validation.
* **Persistencia:** Archivos JSON locales (`data/*.json`) gestionados mediante Jackson (`ObjectMapper` con soporte `JavaTimeModule`) bajo patrón Repository. *(Modalidad autorizada en clase como alternativa ligera a MySQL).*
* **Frontend:** HTML5, CSS3, Bootstrap 5.3 y JavaScript Vanilla (`Fetch API`).

---

## 🏗️ Arquitectura del Proyecto (MVC)

```text
src/main/java/com/saludvida/farmacia/
├── config/          # Carga inicial de datos semilla (SeedDataConfig)
├── controller/      # Controladores REST (/api/categorias, /api/productos, /api/clientes, /api/ventas)
├── dto/             # Objetos de transferencia para solicitudes de venta (VentaRequest, ItemVentaRequest)
├── exception/       # Manejo global de errores y reglas de negocio (GlobalExceptionHandler)
├── model/           # Entidades del dominio POO (Categoria, Producto, Cliente, Venta, DetalleVenta)
├── repository/      # Persistencia genérica y específica en archivos JSON
└── service/         # Lógica de negocio, validaciones y control transaccional de inventario

src/main/resources/static/
├── css/             # Estilos personalizados (styles.css)
├── js/              # Lógica de interfaz, validaciones y consumo de API (api.js, categorias.js, etc.)
├── index.html       # Panel principal y alertas rápidas de inventario
├── categorias.html  # CRUD de Categorías
├── productos.html   # CRUD de Productos e Inventario
├── clientes.html    # CRUD de Clientes
└── ventas.html      # Punto de Venta (POS) e Historial de Facturas
```

---

## 📐 Diagrama de Clases (POO)

```mermaid
classDiagram
    class Categoria {
        -String codigo
        -String nombre
        -String descripcion
        -boolean activo
    }

    class Producto {
        -String codigo
        -String nombre
        -String categoriaCodigo
        -String categoriaNombre
        -BigDecimal precio
        -Integer cantidadDisponible
        -LocalDate fechaVencimiento
        -boolean activo
        +estaVencido(LocalDate fechaReferencia) boolean
    }

    class Cliente {
        -String identificacion
        -String nombre
        -String telefono
        -String correo
        -boolean activo
    }

    class Venta {
        -Integer numeroVenta
        -String clienteIdentificacion
        -String clienteNombre
        -LocalDate fecha
        -List~DetalleVenta~ detalles
        -BigDecimal total
        +recalcularTotal() void
    }

    class DetalleVenta {
        -String productoCodigo
        -String productoNombre
        -Integer cantidad
        -BigDecimal precioUnitario
        -BigDecimal subtotal
    }

    Categoria "1" <-- "0..*" Producto : clasifica
    Cliente "1" <-- "0..*" Venta : realiza
    Venta "1" *-- "1..*" DetalleVenta : contiene
    Producto "1" <-- "0..*" DetalleVenta : referencia
```

---

## 🗄️ Modelo de Datos (Persistencia JSON Relacional)

Aunque el almacenamiento físico se realiza en archivos JSON independientes dentro de la carpeta `/data`, la estructura mantiene claves primarias y referencias lógicas equivalentes a un modelo relacional:

```mermaid
erDiagram
    CATEGORIAS ||--o{ PRODUCTOS : "categoriaCodigo -> codigo"
    CLIENTES ||--o{ VENTAS : "clienteIdentificacion -> identificacion"
    VENTAS ||--|{ DETALLE_VENTA : "embebido en detalles[]"
    PRODUCTOS ||--o{ DETALLE_VENTA : "productoCodigo -> codigo"

    CATEGORIAS {
        string codigo PK
        string nombre
        string descripcion
        boolean activo
    }

    PRODUCTOS {
        string codigo PK
        string nombre
        string categoriaCodigo FK
        string categoriaNombre
        decimal precio
        int cantidadDisponible
        date fechaVencimiento
        boolean activo
    }

    CLIENTES {
        string identificacion PK
        string nombre
        string telefono
        string correo
        boolean activo
    }

    VENTAS {
        int numeroVenta PK "Consecutivo desde 1000 (+10)"
        string clienteIdentificacion FK
        string clienteNombre
        date fecha
        decimal total
    }

    DETALLE_VENTA {
        string productoCodigo FK
        string productoNombre
        int cantidad
        decimal precioUnitario
        decimal subtotal
    }
```

---

## 📋 Historias de Usuario Implementadas

### Historias Base
* **HU01 — Registrar productos:** Gestión completa de catálogo, precios, cantidades y fechas de vencimiento.
* **HU02 — Gestionar categorías:** Creación, edición y desactivación lógica de categorías (`Medicamentos`, `Cuidado personal`, `Higiene`, `Primeros auxilios`, `Vitaminas`).
* **HU03 — Consultar inventario:** Visualización en tiempo real de existencias, alertas visuales por stock en cero y advertencias de productos vencidos.
* **HU04 — Registrar venta:** Facturación con uno o múltiples productos, cálculo dinámico en interfaz y validación estricta en backend.
* **HU05 — Actualizar inventario:** Descuento atómico de existencias al confirmar cada venta (sin ventas parciales en caso de error).

### Historias Adicionales del Equipo
* **HU06 — Gestionar directorio de clientes y estado lógico**
    * **Como** administrador o vendedor de la farmacia, **quiero** registrar, consultar, actualizar y activar o desactivar clientes por su número de identificación, **para** vincular cada venta a un cliente válido sin perder el historial de facturas anteriores cuando un cliente quede inactivo.
    * **Criterios de aceptación:** No se permiten identificaciones duplicadas ni campos obligatorios vacíos; el correo debe tener formato válido; al desactivar un cliente no aparece disponible para nuevas ventas, pero sus ventas históricas conservan sus datos.
* **HU07 — Consultar historial y detalle de facturas de venta**
    * **Como** administrador o vendedor de la farmacia, **quiero** visualizar el listado cronológico de ventas realizadas (identificadas con consecutivo único desde 1000 en incrementos de 10) y desplegar el detalle de productos de cada factura, **para** auditar las operaciones realizadas, verificar los precios cobrados en el momento de la transacción y atender consultas de clientes.
    * **Criterios de aceptación:** Las ventas se ordenan de la más reciente a la más antigua; cada factura muestra cliente, fecha, listado de productos con cantidad, precio unitario, subtotal y total general en COP.

---

## ▶️ Instrucciones de Ejecución

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/Caadaavid/Laboratory4
   cd farmacia
   ```
2. **Requisitos previos:** Tener instalado **JDK 21** y **Maven 3.8+**.
3. **Ejecutar la aplicación:**
    * Desde **IntelliJ IDEA**: Abrir el proyecto, sincronizar Maven y ejecutar la clase `com.saludvida.farmacia.FarmaciaApplication`.
    * Desde **terminal**:
      ```bash
      mvn spring-boot:run
      ```
4. **Acceder a la interfaz web:**
   Abrir el navegador en: **`http://localhost:8080/index.html`**
   *(Al iniciar por primera vez, el sistema crea automáticamente la carpeta `data/` con datos semilla de prueba).*