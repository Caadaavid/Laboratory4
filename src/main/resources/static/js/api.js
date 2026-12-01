const API = {
    async request(url, options = {}) {
        const config = {
            headers: { 'Content-Type': 'application/json' },
            ...options
        };
        const response = await fetch(url, config);
        const text = await response.text();
        const data = text ? JSON.parse(text) : null;

        if (!response.ok) {
            throw new Error(data?.error || `Error HTTP ${response.status}`);
        }
        return data;
    },

    mostrarAlerta(contenedorId, mensaje, tipo = 'success') {
        const contenedor = document.getElementById(contenedorId);
        if (!contenedor) return;
        contenedor.innerHTML = `
            <div class="alert alert-${tipo} alert-dismissible fade show shadow-sm" role="alert">
                <strong>${tipo === 'danger' ? 'Atención:' : 'Información:'}</strong> ${mensaje}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
            </div>
        `;
        window.scrollTo({ top: 0, behavior: 'smooth' });
    },

    formatoCOP(valor) {
        return new Intl.NumberFormat('es-CO', {
            style: 'currency',
            currency: 'COP',
            minimumFractionDigits: 0,
            maximumFractionDigits: 0
        }).format(valor || 0);
    },

    fechaHoyISO() {
        const hoy = new Date();
        const offset = hoy.getTimezoneOffset();
        const local = new Date(hoy.getTime() - offset * 60 * 1000);
        return local.toISOString().split('T')[0];
    }
};