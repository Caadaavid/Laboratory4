let clientesCache = [];

document.addEventListener('DOMContentLoaded', () => {
    cargarClientes();

    document.getElementById('formCliente').addEventListener('submit', guardarCliente);
    document.getElementById('btnCancelar').addEventListener('click', limpiarFormulario);
    document.getElementById('buscador').addEventListener('input', filtrarTabla);
});

async function cargarClientes() {
    try {
        clientesCache = await API.request('/api/clientes');
        renderizarTabla(clientesCache);
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function renderizarTabla(lista) {
    const tbody = document.getElementById('tablaClientes');
    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">No hay clientes registrados.</td></tr>';
        return;
    }

    tbody.innerHTML = lista.map(c => `
        <tr class="${c.activo ? '' : 'table-light text-muted'}">
            <td class="fw-semibold">${c.identificacion}</td>
            <td>${c.nombre}</td>
            <td>${c.telefono}</td>
            <td>${c.correo}</td>
            <td>
                <span class="badge ${c.activo ? 'bg-success' : 'bg-secondary'}">
                    ${c.activo ? 'Activo' : 'Inactivo'}
                </span>
            </td>
            <td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editarCliente('${c.identificacion}')">Editar</button>
                <button class="btn btn-sm ${c.activo ? 'btn-outline-danger' : 'btn-outline-success'}"
                        onclick="cambiarEstado('${c.identificacion}', ${!c.activo})">
                    ${c.activo ? 'Desactivar' : 'Activar'}
                </button>
            </td>
        </tr>
    `).join('');
}

function filtrarTabla(e) {
    const texto = e.target.value.toLowerCase();
    const filtrados = clientesCache.filter(c =>
        c.identificacion.toLowerCase().includes(texto) || c.nombre.toLowerCase().includes(texto)
    );
    renderizarTabla(filtrados);
}

async function guardarCliente(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('modoEdicion').value === 'true';
    const identificacion = document.getElementById('identificacion').value.trim();
    const nombre = document.getElementById('nombre').value.trim();
    const telefono = document.getElementById('telefono').value.trim();
    const correo = document.getElementById('correo').value.trim();

    if (!identificacion || !nombre || !telefono || !correo) {
        API.mostrarAlerta('alertaContainer', 'Todos los campos marcados con * son obligatorios.', 'warning');
        return;
    }
    if (!correo.includes('@') || !correo.includes('.')) {
        API.mostrarAlerta('alertaContainer', 'Ingrese un correo electrónico válido.', 'warning');
        return;
    }

    try {
        if (esEdicion) {
            const actual = clientesCache.find(c => c.identificacion === identificacion);
            await API.request(`/api/clientes/${encodeURIComponent(identificacion)}`, {
                method: 'PUT',
                body: JSON.stringify({ identificacion, nombre, telefono, correo, activo: actual ? actual.activo : true })
            });
            API.mostrarAlerta('alertaContainer', `Cliente ${nombre} actualizado correctamente.`);
        } else {
            await API.request('/api/clientes', {
                method: 'POST',
                body: JSON.stringify({ identificacion, nombre, telefono, correo, activo: true })
            });
            API.mostrarAlerta('alertaContainer', `Cliente ${nombre} registrado correctamente.`);
        }
        limpiarFormulario();
        await cargarClientes();
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function editarCliente(identificacion) {
    const cli = clientesCache.find(c => c.identificacion === identificacion);
    if (!cli) return;

    document.getElementById('modoEdicion').value = 'true';
    document.getElementById('identificacion').value = cli.identificacion;
    document.getElementById('identificacion').disabled = true;
    document.getElementById('nombre').value = cli.nombre;
    document.getElementById('telefono').value = cli.telefono;
    document.getElementById('correo').value = cli.correo;

    document.getElementById('tituloFormulario').textContent = `Editando Cliente (${cli.identificacion})`;
    document.getElementById('btnGuardar').textContent = 'Actualizar Cliente';
    document.getElementById('btnCancelar').classList.remove('d-none');
}

function limpiarFormulario() {
    document.getElementById('formCliente').reset();
    document.getElementById('modoEdicion').value = 'false';
    document.getElementById('identificacion').disabled = false;
    document.getElementById('tituloFormulario').textContent = 'Nuevo Cliente';
    document.getElementById('btnGuardar').textContent = 'Guardar Cliente';
    document.getElementById('btnCancelar').classList.add('d-none');
}

async function cambiarEstado(identificacion, nuevoEstado) {
    const accion = nuevoEstado ? 'activar' : 'desactivar';
    if (!confirm(`¿Seguro que deseas ${accion} al cliente ${identificacion}?`)) return;

    try {
        await API.request(`/api/clientes/${encodeURIComponent(identificacion)}/estado?activo=${nuevoEstado}`, {
            method: 'PATCH'
        });
        API.mostrarAlerta('alertaContainer', `Estado del cliente actualizado.`);
        await cargarClientes();
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}