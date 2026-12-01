let categoriasCache = [];

document.addEventListener('DOMContentLoaded', () => {
    cargarCategorias();

    document.getElementById('formCategoria').addEventListener('submit', guardarCategoria);
    document.getElementById('btnCancelar').addEventListener('click', limpiarFormulario);
    document.getElementById('buscador').addEventListener('input', filtrarTabla);
});

async function cargarCategorias() {
    try {
        categoriasCache = await API.request('/api/categorias');
        renderizarTabla(categoriasCache);
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function renderizarTabla(lista) {
    const tbody = document.getElementById('tablaCategorias');
    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">No hay categorías registradas.</td></tr>';
        return;
    }

    tbody.innerHTML = lista.map(c => `
        <tr class="${c.activo ? '' : 'table-light text-muted'}">
            <td class="fw-semibold">${c.codigo}</td>
            <td>${c.nombre}</td>
            <td>${c.descripcion}</td>
            <td>
                <span class="badge ${c.activo ? 'bg-success' : 'bg-secondary'}">
                    ${c.activo ? 'Activa' : 'Inactiva'}
                </span>
            </td>
            <td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editarCategoria('${c.codigo}')">Editar</button>
                <button class="btn btn-sm ${c.activo ? 'btn-outline-danger' : 'btn-outline-success'}"
                        onclick="cambiarEstado('${c.codigo}', ${!c.activo})">
                    ${c.activo ? 'Desactivar' : 'Activar'}
                </button>
            </td>
        </tr>
    `).join('');
}

function filtrarTabla(e) {
    const texto = e.target.value.toLowerCase();
    const filtradas = categoriasCache.filter(c =>
        c.codigo.toLowerCase().includes(texto) || c.nombre.toLowerCase().includes(texto)
    );
    renderizarTabla(filtradas);
}

async function guardarCategoria(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('modoEdicion').value === 'true';
    const codigo = document.getElementById('codigo').value.trim();
    const nombre = document.getElementById('nombre').value.trim();
    const descripcion = document.getElementById('descripcion').value.trim();

    if (!codigo || !nombre || !descripcion) {
        API.mostrarAlerta('alertaContainer', 'Todos los campos marcados con * son obligatorios.', 'warning');
        return;
    }

    try {
        if (esEdicion) {
            const actual = categoriasCache.find(c => c.codigo === codigo);
            await API.request(`/api/categorias/${encodeURIComponent(codigo)}`, {
                method: 'PUT',
                body: JSON.stringify({ codigo, nombre, descripcion, activo: actual ? actual.activo : true })
            });
            API.mostrarAlerta('alertaContainer', `Categoría ${codigo} actualizada correctamente.`);
        } else {
            await API.request('/api/categorias', {
                method: 'POST',
                body: JSON.stringify({ codigo, nombre, descripcion, activo: true })
            });
            API.mostrarAlerta('alertaContainer', `Categoría ${codigo} creada correctamente.`);
        }
        limpiarFormulario();
        await cargarCategorias();
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}

function editarCategoria(codigo) {
    const cat = categoriasCache.find(c => c.codigo === codigo);
    if (!cat) return;

    document.getElementById('modoEdicion').value = 'true';
    document.getElementById('codigo').value = cat.codigo;
    document.getElementById('codigo').disabled = true;
    document.getElementById('nombre').value = cat.nombre;
    document.getElementById('descripcion').value = cat.descripcion;
    document.getElementById('tituloFormulario').textContent = `Editando Categoría (${cat.codigo})`;
    document.getElementById('btnGuardar').textContent = 'Actualizar Categoría';
    document.getElementById('btnCancelar').classList.remove('d-none');
}

function limpiarFormulario() {
    document.getElementById('formCategoria').reset();
    document.getElementById('modoEdicion').value = 'false';
    document.getElementById('codigo').disabled = false;
    document.getElementById('tituloFormulario').textContent = 'Nueva Categoría';
    document.getElementById('btnGuardar').textContent = 'Guardar Categoría';
    document.getElementById('btnCancelar').classList.add('d-none');
}

async function cambiarEstado(codigo, nuevoEstado) {
    const accion = nuevoEstado ? 'activar' : 'desactivar';
    if (!confirm(`¿Seguro que deseas ${accion} la categoría ${codigo}?`)) return;

    try {
        await API.request(`/api/categorias/${encodeURIComponent(codigo)}/estado?activo=${nuevoEstado}`, {
            method: 'PATCH'
        });
        API.mostrarAlerta('alertaContainer', `Categoría ${codigo} actualizada.`);
        await cargarCategorias();
    } catch (err) {
        API.mostrarAlerta('alertaContainer', err.message, 'danger');
    }
}