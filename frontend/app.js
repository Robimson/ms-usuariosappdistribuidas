document.addEventListener('DOMContentLoaded', () => {
    const API_ENTREGAS = 'http://localhost:8092/api/entregas';
    const API_CLIENTES = 'http://localhost:8092/api/clientes';

    let allDeliveries = [];
    let allClients = [];

    const STATUS_MAP = {
        'PENDIENTE': { class: 'status-PENDIENTE', label: 'En Espera', icon: '⏳' },
        'ENVIADO':   { class: 'status-ENVIADO',   label: 'En Camino', icon: '🚚' },
        'ENTREGADO': { class: 'status-ENTREGADO', label: 'Entregado', icon: '✅' },
        'CANCELADO': { class: 'status-CANCELADO', label: 'Cancelado', icon: '❌' }
    };

    window.showSection = (sectionId) => {
        document.getElementById('section-entregas').classList.add('hidden');
        document.getElementById('section-clientes').classList.add('hidden');
        document.getElementById(`section-${sectionId}`).classList.remove('hidden');

        document.querySelectorAll('.nav-btn').forEach(btn => btn.classList.remove('active'));
        document.getElementById(`btn-nav-${sectionId}`).classList.add('active');

        if(sectionId === 'clientes') fetchClients();
        if(sectionId === 'entregas') { fetchDeliveries(); fetchStats(); }
    };

    const showToast = (message, type = 'success') => {
        const container = document.getElementById('toast-container');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.innerHTML = `<span>${type === 'success' ? '✅' : '❌'}</span> ${message}`;
        container.appendChild(toast);
        setTimeout(() => { toast.style.opacity = '0'; setTimeout(() => toast.remove(), 500); }, 4000);
    };

    const performSearch = () => {
        const term = document.getElementById('search-input').value.trim().toLowerCase();
        const resetBtn = document.getElementById('reset-search-btn');

        if (term === "") {
            renderDeliveries(allDeliveries);
            resetBtn.style.display = 'none';
            return;
        }

        const filtered = allDeliveries.filter(d =>
            d.orderId.toString().includes(term) ||
            (d.trackingNumber && d.trackingNumber.toLowerCase().includes(term)) ||
            (d.clienteNombre && d.clienteNombre.toLowerCase().includes(term))
        );

        renderDeliveries(filtered);
        resetBtn.style.display = 'inline-block';
    };

    document.getElementById('search-input').oninput = performSearch;
    document.getElementById('reset-search-btn').onclick = () => {
        document.getElementById('search-input').value = '';
        performSearch();
    };

    const fetchClients = async () => {
        try {
            const res = await fetch(API_CLIENTES);
            allClients = await res.json();
            renderClients();
            updateClientDropdown();
        } catch (e) { showToast('Error al cargar clientes', 'error'); }
    };

    const renderClients = () => {
        const tbody = document.getElementById('clients-table-body');
        tbody.innerHTML = allClients.map(c => `
            <tr>
                <td><strong>${c.cedula}</strong></td>
                <td>${c.nombre}</td>
                <td>${c.email}</td>
                <td>${c.telefono || 'N/A'}</td>
                <td>
                    <button class="button" onclick="deleteClient(${c.id})" style="padding:5px 10px; background:#fee2e2; color:#ef4444;">Eliminar</button>
                </td>
            </tr>
        `).join('');
    };

    const updateClientDropdown = () => {
        const select = document.getElementById('delivery-cliente-id');
        select.innerHTML = '<option value="">-- Seleccione un cliente --</option>' +
            allClients.map(c => `<option value="${c.id}">${c.nombre} (${c.cedula})</option>`).join('');
    };

    document.getElementById('client-form').onsubmit = async (e) => {
        e.preventDefault();
        const cedula = document.getElementById('client-cedula').value;

        if (cedula.length !== 10 || isNaN(cedula)) {
            showToast('La cédula debe tener exactamente 10 números', 'error');
            return;
        }

        const client = {
            cedula: cedula,
            nombre: document.getElementById('client-nombre').value,
            email: document.getElementById('client-email').value,
            telefono: document.getElementById('client-telefono').value
        };

        const res = await fetch(API_CLIENTES, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(client)
        });
        if(res.ok) { showToast('Cliente guardado'); closeModals(); fetchClients(); }
    };

    window.deleteClient = async (id) => {
        if(!confirm('¿Eliminar cliente?')) return;
        const res = await fetch(`${API_CLIENTES}/${id}`, { method: 'DELETE' });
        if(res.ok) { showToast('Cliente eliminado'); fetchClients(); }
        else { showToast('No se puede eliminar: tiene entregas activas', 'error'); }
    };

    const fetchDeliveries = async () => {
        try {
            const res = await fetch(API_ENTREGAS);
            allDeliveries = await res.json();
            renderDeliveries(allDeliveries);
        } catch (e) { showToast('Error al conectar con servidor', 'error'); }
    };

    const renderDeliveries = (list) => {
        const grid = document.getElementById('deliveries-grid');
        grid.innerHTML = list.map(d => {
            const config = STATUS_MAP[d.status] || STATUS_MAP.PENDIENTE;
            return `
                <div class="delivery-card">
                    <div class="card-header">
                        <h3>Orden #${d.orderId}</h3>
                        <span class="status-badge ${config.class}">${config.icon} ${config.label}</span>
                    </div>
                    <div class="card-body">
                        <p><strong>👤 Cliente:</strong> ${d.clienteNombre || 'ID: ' + d.clienteId}</p>
                        <p><strong>🏠 Destino:</strong> ${d.address}</p>
                        <p><strong>📦 Tracking:</strong> <code style="background:#f1f5f9; padding:2px 5px;">${d.trackingNumber || 'Generando...'}</code></p>
                    </div>
                    <div class="card-footer">
                        <button class="card-button delete-btn" onclick="deleteDelivery(${d.id})">Eliminar</button>
                    </div>
                </div>
            `;
        }).join('');
    };

    const fetchStats = async () => {
        const res = await fetch(`${API_ENTREGAS}/estadisticas`);
        const stats = await res.json();
        document.getElementById('count-pendiente').textContent = stats.PENDIENTE || 0;
        document.getElementById('count-enviado').textContent = stats.ENVIADO || 0;
        document.getElementById('count-entregado').textContent = stats.ENTREGADO || 0;
    };

    document.getElementById('delivery-form').onsubmit = async (e) => {
        e.preventDefault();
        const delivery = {
            clienteId: parseInt(document.getElementById('delivery-cliente-id').value),
            orderId: parseInt(document.getElementById('order-id').value),
            address: document.getElementById('address').value,
            status: document.getElementById('status').value
        };
        const res = await fetch(API_ENTREGAS, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(delivery)
        });
        if(res.ok) { showToast('Entrega programada'); closeModals(); fetchDeliveries(); fetchStats(); }
    };

    window.deleteDelivery = async (id) => {
        if(!confirm('¿Eliminar entrega?')) return;
        await fetch(`${API_ENTREGAS}/${id}`, { method: 'DELETE' });
        showToast('Entrega eliminada');
        fetchDeliveries(); fetchStats();
    };

    // --- MODALES ---
    const closeModals = () => {
        document.getElementById('delivery-modal').classList.add('hidden');
        document.getElementById('client-modal').classList.add('hidden');
        document.getElementById('modal-backdrop').classList.add('hidden');
    };

    document.getElementById('add-delivery-btn').onclick = () => {
        if(allClients.length === 0) { showToast('Registra un cliente primero', 'error'); return; }
        document.getElementById('delivery-modal').classList.remove('hidden');
        document.getElementById('modal-backdrop').classList.remove('hidden');
    };

    document.getElementById('add-client-btn').onclick = () => {
        document.getElementById('client-modal').classList.remove('hidden');
        document.getElementById('modal-backdrop').classList.remove('hidden');
    };

    document.getElementById('close-modal-btn').onclick = closeModals;
    document.getElementById('close-client-modal-btn').onclick = closeModals;
    document.getElementById('modal-backdrop').onclick = closeModals;

    fetchClients(); fetchDeliveries(); fetchStats();
});