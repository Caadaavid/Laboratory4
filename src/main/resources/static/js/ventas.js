let productosDisponibles = [];
let ventasHistorial = [];
let carrito = [];

document.addEventListener('DOMContentLoaded', async () => {
    document.getElementById('fechaVenta').value = API.fechaHoyISO();

    await Promise.all([
        cargarClientesSelect(),
        cargarProductosSelect(),
        cargarHistorialVentas()
    ]);

    document.getElementById('productoSelect').addEventListener('change', mostrarInfoProducto);
    document.getElementById('fechaVenta').addEventListener('change', mostrarInfoProducto);
    document.getElementById('btnAgregarItem').addEventListener('click', agregarItemAlCarrito);
    document.getElementById('btnLimpiarVenta').addEventListener('click', limpiarVenta);
    document.getElementById('btnConfirmarVenta').addEventListener('click', confirmarVenta);
});

async function cargarClientesSelect() {
    try {
        const clientes = await API.request('/api/clientes?soloActivos=true');
        const select = document.getElementById('clienteSelect');
        select.innerHTML = '<option value="">Seleccione un cliente...</option>' +
            clientes.map(c => `<option value="${c.identificacion}">${c.nombre} — CC ${c.identificacion}</option>`).join('');
    } catch (err) {
        API.mostrarAlerta('alertaContainer', 'Error cargando clientes: ' + err.message, 'danger');
    }
}

async function cargarProductosSelect() {
    try {
        productosDisponibles = await API.request('/api/productos?soloActivos=true');
        const select = document.getElementById('productoSelect');
        select.innerHTML = '<option value="">Seleccione un producto...</option>' +
            productosDisponibles.map(p =>
                `<option value="${p.codigo}">${p.nombre} (${p.codigo}) — ${API.formatoCOP(p.precio)} | Stock: ${p.cantidadDisponible}</option>`
            ).join('');
    } catch (err) {
        API.mostrarAlerta('alertaContainer', 'Error cargando productos: ' + err.message, 'danger');
    }
}

function mostrarInfoProducto() {
    const codigo = document.getElementById('productoSelect').value;
    const fechaVenta = document.getElementById('fechaVenta').value || API.fechaHoyISO();
    const infoDiv = document.getElementById('infoProductoSeleccionado');

    if (!codigo) {
        infoDiv.innerHTML = '';
        return;
    }

    const prod = productosDisponibles.find(p => p.codigo === codigo);
    if (!prod) return;

    const vencido = prod.fechaVencimiento < fechaVenta;
    const sinStock = prod.cantidadDisponible <= 0;

    if (vencido) {
        infoDiv.innerHTML = `<span class="text-danger fw-bold">⚠ Advertencia: Este producto venció el ${prod.fechaVencimiento} y no puede venderse.</span>`;
    } else if (sinStock) {
        infoDiv.innerHTML = `<span class="text-warning text-dark fw-bold">⚠ Advertencia: Este producto no tiene existencias disponibles (Stock: 0).</span>`;
    } else {
        infoDiv.innerHTML = `<span class="text-success">✔ Disponible: <strong>${prod.cantidadDisponible}</strong> unidades | Vence: <strong>${prod.fechaVencimiento}</strong> | Precio: <strong>${API.formatoCOP(prod.precio)}</strong></span>`;
    }
}

function agregarItemAlCarrito() {
    const codigo = document.getElementById('productoSelect').value;
    const cantidad = parseInt(document.getElementById('cantidadInput').value, 10);
    const fechaVenta = document.getElementById('fechaVenta').value || API.fechaHoyISO();

    if (!codigo) {
        API.mostrarAlerta('alertaContainer', 'Seleccione un producto antes de agregar.', 'warning');
        return;
    }
    if (isNaN(cantidad) || cantidad <= 0 || !Number.isInteger(cantidad)) {
        API.mostrarAlerta('alertaContainer', 'La cantidad debe ser un número entero mayor que cero.', 'warning');
        return;
    }

    const prod = productosDisponibles.find(p => p.codigo === codigo);
    if (!prod) return;

    if (prod.fechaVencimiento < fechaVenta) {
        API.mostrarAlerta('alertaContainer', `No se puede agregar "${prod.nombre}" porque está vencido (${prod.fechaVencimiento}).`, 'danger');
        return;
    }

    if (prod.cantidadDisponible <= 0) {
        API.mostrarAlerta('alertaContainer', `No hay existencias disponibles para "${prod.nombre}".`, 'danger');
        return;
    }

    const existente = carrito.find(item => item.productoCodigo === codigo);
    const cantidadTotal = (existente ? existente.cantidad : 0) + cantidad;

    if (cantidadTotal > prod.cantidadDisponible) {
        API.mostrarAlerta('alertaContainer',
            `Inventario insuficiente para "${prod.nombre}". Disponible: ${prod.cantidadDisponible}, solicitado en total: ${cantidadTotal}.`,
            'danger'
        );
        return;
    }

    if (existente) {
        existente.cantidad = cantidadTotal;
        existente.subtotal = existente.cantidad * existente.precioUnitario;
    } else {
        carrito.push({
            productoCodigo: prod.codigo,
            productoNombre: prod.nombre,
            cantidad: cantidad,
            precioUnitario: prod.precio,
            subtotal: cantidad * prod.precio
        });
    }

    document.getElementById('cantidadInput').value = 1;
    renderizarDetalleActual();
}

function renderizarDetalleActual() {
    const tbody = document.getElementById('tablaDetalleActual');
    const totalTexto = document.getElementById('totalVentaTexto');

    if (carrito.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">Agregue al menos un producto para iniciar la venta.</td></tr>';
        totalTexto.textContent = API.formatoCOP(0);
        return;
    }

    let total = 0;
    tbody.innerHTML = carrito.map((item, idx) => {
        total += item.subtotal;
        return `
            <tr>
                <td class="fw-semibold">${item.productoCodigo}</td>
                <td>${item.productoNombre}</td>
                <td class="text-center">${item.cantidad}</td>
                <td class="text-end">${API.formatoCOP(item.precioUnitario)}</td>
                <td class="text-end fw-semibold">${API.formatoCOP(item.subtotal)}</td>
                <td class="text-center">
                    <button type="button" class="btn btn-sm btn-outline-danger" onclick="quitarItem(${idx})">✕</button>
                </td>
            </tr>
        `;
    }).join('');

    totalTexto.textContent = API.formatoCOP(total);
}

function quitarItem(indice) {
    carrito.splice(indice, 1);
    renderizarDetalleActual();
}

function limpiarVenta() {
    carrito = [];
    document.getElementById('clienteSelect').value = '';
    document.getElementById('productoSelect').value = '';
    document.getElementById('cantidadInput').value = 1;
    document.getElementById('infoProductoSeleccionado').innerHTML = '';
    renderizarDetalleActual();
}

async function confirmarVenta() {
    const clienteIdentificacion = document.getElementById('clienteSelect').value;
    const fecha = document.getElementById('fechaVenta').value;

    if (!clienteIdentificacion) {
        API.mostrarAlerta('alertaContainer', 'Debe seleccionar un cliente para registrar la venta.', 'warning');
        return;
    }
    if (!fecha) {
        API.mostrarAlerta('alertaContainer', 'Debe indicar la fecha de la venta.', 'warning');
        return;
    }
    if (carrito.length === 0) {
        API.mostrarAlerta('alertaContainer', 'La venta debe contener por lo menos un producto.', 'warning');
        return;
    }

    const payload = {
        clienteIdentificacion,
        fecha,
        items: carrito.map(item => ({
            productoCodigo: item.productoCodigo,
            cantidad: item.cantidad
        }))
    };

    try {
        const ventaCreada = await API.request('/api/ventas', {
            method: 'POST',
            body: JSON.stringify(payload)
        });

        API.mostrarAlerta('alertaContainer',
            `¡Venta #${ventaCreada.numeroVenta} registrada con éxito! Total: ${API.formatoCOP(ventaCreada.total)}. Inventario actualizado.`
        );
        limpiarVenta();
        await Promise.all([cargarProductosSelect(), cargarHistorialVentas()]);
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

async function cargarHistorialVentas() {
    try {
        ventasHistorial = await API.request('/api/ventas');
        const tbody = document.getElementById('tablaHistorialVentas');

        if (ventasHistorial.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">Aún no se han registrado ventas.</td></tr>';
            return;
        }

        tbody.innerHTML = ventasHistorial.map(v => `
            <tr>
                <td class="fw-bold text-primary">#${v.numeroVenta}</td>
                <td>${v.fecha}</td>
                <td>${v.clienteNombre} <small class="text-muted">(${v.clienteIdentificacion})</small></td>
                <td>${v.detalles.length} ítem(s)</td>
                <td class="text-end fw-bold text-success">${API.formatoCOP(v.total)}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-secondary" onclick="verDetalleVenta(${v.numeroVenta})">Ver Factura</button>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function verDetalleVenta(numeroVenta) {
    const venta = ventasHistorial.find(v => v.numeroVenta === numeroVenta);
    if (!venta) return;

    document.getElementById('modalTituloVenta').textContent = `Venta #${venta.numeroVenta} — ${venta.fecha}`;
    document.getElementById('modalCuerpoVenta').innerHTML = `
        <p class="mb-2"><strong>Cliente:</strong> ${venta.clienteNombre} (ID: ${venta.clienteIdentificacion})</p>
        <div class="table-responsive">
            <table class="table table-sm table-bordered mb-0">
                <thead>
                    <tr>
                        <th>Código</th>
                        <th>Producto</th>
                        <th class="text-center">Cantidad</th>
                        <th class="text-end">Precio Unitario</th>
                        <th class="text-end">Subtotal</th>
                    </tr>
                </thead>
                <tbody>
                    ${venta.detalles.map(d => `
                        <tr>
                            <td>${d.productoCodigo}</td>
                            <td>${d.productoNombre}</td>
                            <td class="text-center">${d.cantidad}</td>
                            <td class="text-end">${API.formatoCOP(d.precioUnitario)}</td>
                            <td class="text-end">${API.formatoCOP(d.subtotal)}</td>
                        </tr>
                    `).join('')}
                </tbody>
                <tfoot>
                    <tr class="table-light">
                        <th colspan="4" class="text-end">TOTAL:</th>
                        <th class="text-end text-success">${API.formatoCOP(venta.total)}</th>
                    </tr>
                </tfoot>
            </table>
        </div>
    `;

    const modal = new bootstrap.Modal(document.getElementById('modalDetalleVenta'));
    modal.show();
}