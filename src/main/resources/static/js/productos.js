let productosCache = [];

document.addEventListener('DOMContentLoaded', async () => {
    await cargarCategoriasSelect();
    await cargarProductos();

    document.getElementById('formProducto').addEventListener('submit', guardarProducto);
    document.getElementById('btnCancelar').addEventListener('click', limpiarFormulario);
    document.getElementById('buscador').addEventListener('input', filtrarTabla);
});

async function cargarCategoriasSelect() {
    try {
        const categorias = await API.request('/api/categorias?soloActivas=true');
        const select = document.getElementById('categoriaCodigo');
        select.innerHTML = '<option value="">Seleccione una categoría...</option>' +
            categorias.map(c => `<option value="${c.codigo}">${c.nombre} (${c.codigo})</option>`).join('');
    } catch (err) {
        API.mostrarAlerta('alertaContainer', 'Error cargando categorías: ' + err.message, 'danger');
    }
}

async function cargarProductos() {
    try {
        productosCache = await API.request('/api/productos');
        renderizarTabla(productosCache);
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function renderizarTabla(lista) {
    const tbody = document.getElementById('tablaProductos');
    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted py-3">No hay productos registrados.</td></tr>';
        return;
    }

    const hoy = API.fechaHoyISO();

    tbody.innerHTML = lista.map(p => {
        const vencido = p.fechaVencimiento < hoy;
        const sinStock = p.cantidadDisponible === 0;

        let badgeStock = `<span class="fw-semibold">${p.cantidadDisponible}</span>`;
        if (sinStock) {
            badgeStock = `<span class="badge bg-warning text-dark">0 (Sin stock)</span>`;
        }

        let badgeVenc = p.fechaVencimiento;
        if (vencido) {
            badgeVenc = `<span class="badge bg-danger" title="Producto vencido">${p.fechaVencimiento} (Vencido)</span>`;
        }

        return `
            <tr class="${p.activo ? '' : 'table-light text-muted'}">
                <td class="fw-semibold">${p.codigo}</td>
                <td>${p.nombre}</td>
                <td>${p.categoriaNombre || p.categoriaCodigo}</td>
                <td>${API.formatoCOP(p.precio)}</td>
                <td>${badgeStock}</td>
                <td>${badgeVenc}</td>
                <td>
                    <span class="badge ${p.activo ? 'bg-success' : 'bg-secondary'}">
                        ${p.activo ? 'Activo' : 'Inactivo'}
                    </span>
                </td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="editarProducto('${p.codigo}')">Editar</button>
                    <button class="btn btn-sm ${p.activo ? 'btn-outline-danger' : 'btn-outline-success'}"
                            onclick="cambiarEstado('${p.codigo}', ${!p.activo})">
                        ${p.activo ? 'Desactivar' : 'Activar'}
                    </button>
                </td>
            </tr>
        `;
    }).join('');
}

function filtrarTabla(e) {
    const texto = e.target.value.toLowerCase();
    const filtrados = productosCache.filter(p =>
        p.codigo.toLowerCase().includes(texto) ||
        p.nombre.toLowerCase().includes(texto) ||
        (p.categoriaNombre && p.categoriaNombre.toLowerCase().includes(texto))
    );
    renderizarTabla(filtrados);
}

async function guardarProducto(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('modoEdicion').value === 'true';
    const codigo = document.getElementById('codigo').value.trim();
    const nombre = document.getElementById('nombre').value.trim();
    const categoriaCodigo = document.getElementById('categoriaCodigo').value;
    const precio = parseFloat(document.getElementById('precio').value);
    const cantidadDisponible = parseInt(document.getElementById('cantidadDisponible').value, 10);
    const fechaVencimiento = document.getElementById('fechaVencimiento').value;

    if (!codigo || !nombre || !categoriaCodigo || !fechaVencimiento) {
        API.mostrarAlerta('alertaContainer', 'Todos los campos marcados con * son obligatorios.', 'warning');
        return;
    }
    if (isNaN(precio) || precio <= 0) {
        API.mostrarAlerta('alertaContainer', 'El precio debe ser mayor que cero.', 'warning');
        return;
    }
    if (isNaN(cantidadDisponible) || cantidadDisponible < 0 || !Number.isInteger(cantidadDisponible)) {
        API.mostrarAlerta('alertaContainer', 'La cantidad disponible debe ser un entero mayor o igual a cero.', 'warning');
        return;
    }

    try {
        if (esEdicion) {
            const actual = productosCache.find(p => p.codigo === codigo);
            await API.request(`/api/productos/${encodeURIComponent(codigo)}`, {
                method: 'PUT',
                body: JSON.stringify({
                    codigo,
                    nombre,
                    categoriaCodigo,
                    precio,
                    cantidadDisponible,
                    fechaVencimiento,
                    activo: actual ? actual.activo : true
                })
            });
            API.mostrarAlerta('alertaContainer', `Producto ${codigo} actualizado correctamente.`);
        } else {
            await API.request('/api/productos', {
                method: 'POST',
                body: JSON.stringify({
                    codigo,
                    nombre,
                    categoriaCodigo,
                    precio,
                    cantidadDisponible,
                    fechaVencimiento,
                    activo: true
                })
            });
            API.mostrarAlerta('alertaContainer', `Producto ${codigo} registrado correctamente.`);
        }
        limpiarFormulario();
        await cargarProductos();
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function editarProducto(codigo) {
    const prod = productosCache.find(p => p.codigo === codigo);
    if (!prod) return;

    document.getElementById('modoEdicion').value = 'true';
    document.getElementById('codigo').value = prod.codigo;
    document.getElementById('codigo').disabled = true;
    document.getElementById('nombre').value = prod.nombre;
    document.getElementById('categoriaCodigo').value = prod.categoriaCodigo;
    document.getElementById('precio').value = prod.precio;
    document.getElementById('cantidadDisponible').value = prod.cantidadDisponible;
    document.getElementById('fechaVencimiento').value = prod.fechaVencimiento;

    document.getElementById('tituloFormulario').textContent = `Editando Producto (${prod.codigo})`;
    document.getElementById('btnGuardar').textContent = 'Actualizar Producto';
    document.getElementById('btnCancelar').classList.remove('d-none');
}

function limpiarFormulario() {
    document.getElementById('formProducto').reset();
    document.getElementById('modoEdicion').value = 'false';
    document.getElementById('codigo').disabled = false;
    document.getElementById('tituloFormulario').textContent = 'Nuevo Producto';
    document.getElementById('btnGuardar').textContent = 'Guardar Producto';
    document.getElementById('btnCancelar').classList.add('d-none');
}

async function cambiarEstado(codigo, nuevoEstado) {
    const accion = nuevoEstado ? 'activar' : 'desactivar';
    if (!confirm(`¿Seguro que deseas ${accion} el producto ${codigo}?`)) return;

    try {
        await API.request(`/api/productos/${encodeURIComponent(codigo)}/estado?activo=${nuevoEstado}`, {
            method: 'PATCH'
        });
        API.mostrarAlerta('alertaContainer', `Producto ${codigo} actualizado.`);
        await cargarProductos();
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}