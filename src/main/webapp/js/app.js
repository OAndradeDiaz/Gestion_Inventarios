// ===== VARIABLES GLOBALES =====
let usuarioActual = null;
let formularioActual = 'proveedores';
let idEnEdicion = null;

// ===== INICIALIZACIÓN =====
document.addEventListener('DOMContentLoaded', function() {
    usuarioActual = localStorage.getItem('usuario');
    if (!usuarioActual) {
        window.location.href = 'index.html';
    }
    cargarDashboard();
});

// ===== FUNCIONES DE NAVEGACIÓN =====
function mostrarSeccion(seccion) {
    // Ocultar todas las secciones
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    
    // Ocultar todos los items del menú activos
    document.querySelectorAll('.menu-item').forEach(m => m.classList.remove('active'));
    
    // Mostrar la sección seleccionada
    document.getElementById(`section-${seccion}`).classList.add('active');
    document.getElementById(`menu-${seccion}`).classList.add('active');
    
    // Cargar datos según la sección
    if (seccion === 'dashboard') {
        cargarDashboard();
    } else if (seccion === 'proveedores') {
        cargarProveedores();
    } else if (seccion === 'productos') {
        cargarProductos();
    } else if (seccion === 'clientes') {
        cargarClientes();
    } else if (seccion === 'pedidos') {
        cargarPedidos();
    } else if (seccion === 'entregas') {
        cargarEntregas();
    }
}

function logout() {
    localStorage.removeItem('usuario');
    window.location.href = 'index.html';
}

// ===== DASHBOARD =====
async function cargarDashboard() {
    try {
        const [productos, pedidos, clientes, proveedores] = await Promise.all([
            obtenerProductos(),
            obtenerPedidos(),
            obtenerClientes(),
            obtenerProveedores()
        ]);
        
        document.getElementById('stat-productos').textContent = productos.length;
        document.getElementById('stat-pedidos').textContent = pedidos.length;
        document.getElementById('stat-clientes').textContent = clientes.length;
        document.getElementById('stat-proveedores').textContent = proveedores.length;
    } catch (error) {
        console.error('Error cargando dashboard:', error);
    }
}

// ===== PROVEEDORES =====
async function cargarProveedores() {
    try {
        const proveedores = await obtenerProveedores();
        let html = '<table><thead><tr><th>ID</th><th>Nombre</th><th>Contacto</th><th>Teléfono</th><th>Email</th><th>Acciones</th></tr></thead><tbody>';
        
        proveedores.forEach(p => {
            html += `<tr>
                <td>${p.idProveedor}</td>
                <td>${p.nombre}</td>
                <td>${p.contacto}</td>
                <td>${p.telefono}</td>
                <td>${p.email}</td>
                <td>
                    <button class="btn-edit" onclick="editarProveedor(${p.idProveedor})">Editar</button>
                    <button class="btn-delete" onclick="eliminarProveedor(${p.idProveedor})">Eliminar</button>
                </td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        document.getElementById('proveedores-list').innerHTML = html;
    } catch (error) {
        console.error('Error cargando proveedores:', error);
    }
}

function abrirFormularioProveedor() {
    formularioActual = 'proveedores';
    idEnEdicion = null;
    document.getElementById('modal-title').textContent = 'Nuevo Proveedor';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Nombre:</label>
            <input type="text" id="form-nombre" required>
        </div>
        <div class="form-group">
            <label>Contacto:</label>
            <input type="text" id="form-contacto" required>
        </div>
        <div class="form-group">
            <label>Teléfono:</label>
            <input type="text" id="form-telefono" required>
        </div>
        <div class="form-group">
            <label>Email:</label>
            <input type="email" id="form-email" required>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

function editarProveedor(id) {
    formularioActual = 'proveedores';
    idEnEdicion = id;
    document.getElementById('modal-title').textContent = 'Editar Proveedor';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Nombre:</label>
            <input type="text" id="form-nombre" required>
        </div>
        <div class="form-group">
            <label>Contacto:</label>
            <input type="text" id="form-contacto" required>
        </div>
        <div class="form-group">
            <label>Teléfono:</label>
            <input type="text" id="form-telefono" required>
        </div>
        <div class="form-group">
            <label>Email:</label>
            <input type="email" id="form-email" required>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

async function eliminarProveedor(id) {
    if (!confirm('¿Seguro que desea eliminar este proveedor?')) return;
    try {
        await eliminarProveedor(id);
        cargarProveedores();
        mostrarAlerta('Proveedor eliminado correctamente', 'success');
    } catch (error) {
        mostrarAlerta('Error al eliminar: ' + error.message, 'error');
    }
}

// ===== PRODUCTOS =====
async function cargarProductos() {
    try {
        const productos = await obtenerProductos();
        let html = '<table><thead><tr><th>ID</th><th>Nombre</th><th>Descripción</th><th>Precio</th><th>Stock</th><th>Proveedor</th><th>Acciones</th></tr></thead><tbody>';
        
        productos.forEach(p => {
            html += `<tr>
                <td>${p.idProducto}</td>
                <td>${p.nombre}</td>
                <td>${p.descripcion}</td>
                <td>$${p.precio}</td>
                <td>${p.stock}</td>
                <td>${p.proveedor ? p.proveedor.nombre : 'N/A'}</td>
                <td>
                    <button class="btn-edit" onclick="editarProducto(${p.idProducto})">Editar</button>
                    <button class="btn-delete" onclick="eliminarProductoAction(${p.idProducto})">Eliminar</button>
                </td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        document.getElementById('productos-list').innerHTML = html;
    } catch (error) {
        console.error('Error cargando productos:', error);
    }
}

async function abrirFormularioProducto() {
    formularioActual = 'productos';
    idEnEdicion = null;
    const proveedores = await obtenerProveedores();
    let opciones = '';
    proveedores.forEach(p => {
        opciones += `<option value="${p.idProveedor}">${p.nombre}</option>`;
    });
    
    document.getElementById('modal-title').textContent = 'Nuevo Producto';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Nombre:</label>
            <input type="text" id="form-nombre" required>
        </div>
        <div class="form-group">
            <label>Descripción:</label>
            <textarea id="form-descripcion"></textarea>
        </div>
        <div class="form-group">
            <label>Precio:</label>
            <input type="number" id="form-precio" step="0.01" required>
        </div>
        <div class="form-group">
            <label>Stock:</label>
            <input type="number" id="form-stock" required>
        </div>
        <div class="form-group">
            <label>Proveedor:</label>
            <select id="form-proveedor" required>${opciones}</select>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

async function editarProducto(id) {
    formularioActual = 'productos';
    idEnEdicion = id;
    const proveedores = await obtenerProveedores();
    let opciones = '';
    proveedores.forEach(p => {
        opciones += `<option value="${p.idProveedor}">${p.nombre}</option>`;
    });
    
    document.getElementById('modal-title').textContent = 'Editar Producto';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Nombre:</label>
            <input type="text" id="form-nombre" required>
        </div>
        <div class="form-group">
            <label>Descripción:</label>
            <textarea id="form-descripcion"></textarea>
        </div>
        <div class="form-group">
            <label>Precio:</label>
            <input type="number" id="form-precio" step="0.01" required>
        </div>
        <div class="form-group">
            <label>Stock:</label>
            <input type="number" id="form-stock" required>
        </div>
        <div class="form-group">
            <label>Proveedor:</label>
            <select id="form-proveedor" required>${opciones}</select>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

async function eliminarProductoAction(id) {
    if (!confirm('¿Seguro que desea eliminar este producto?')) return;
    try {
        await eliminarProducto(id);
        cargarProductos();
        mostrarAlerta('Producto eliminado correctamente', 'success');
    } catch (error) {
        mostrarAlerta('Error al eliminar: ' + error.message, 'error');
    }
}

// ===== CLIENTES =====
async function cargarClientes() {
    try {
        const clientes = await obtenerClientes();
        let html = '<table><thead><tr><th>ID</th><th>Nombre</th><th>Dirección</th><th>Teléfono</th><th>Email</th><th>Acciones</th></tr></thead><tbody>';
        
        clientes.forEach(c => {
            html += `<tr>
                <td>${c.idCliente}</td>
                <td>${c.nombre}</td>
                <td>${c.direccion}</td>
                <td>${c.telefono}</td>
                <td>${c.email}</td>
                <td>
                    <button class="btn-edit" onclick="editarCliente(${c.idCliente})">Editar</button>
                    <button class="btn-delete" onclick="eliminarClienteAction(${c.idCliente})">Eliminar</button>
                </td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        document.getElementById('clientes-list').innerHTML = html;
    } catch (error) {
        console.error('Error cargando clientes:', error);
    }
}

function abrirFormularioCliente() {
    formularioActual = 'clientes';
    idEnEdicion = null;
    document.getElementById('modal-title').textContent = 'Nuevo Cliente';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Nombre:</label>
            <input type="text" id="form-nombre" required>
        </div>
        <div class="form-group">
            <label>Dirección:</label>
            <textarea id="form-direccion" required></textarea>
        </div>
        <div class="form-group">
            <label>Teléfono:</label>
            <input type="text" id="form-telefono" required>
        </div>
        <div class="form-group">
            <label>Email:</label>
            <input type="email" id="form-email" required>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

function editarCliente(id) {
    formularioActual = 'clientes';
    idEnEdicion = id;
    document.getElementById('modal-title').textContent = 'Editar Cliente';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Nombre:</label>
            <input type="text" id="form-nombre" required>
        </div>
        <div class="form-group">
            <label>Dirección:</label>
            <textarea id="form-direccion" required></textarea>
        </div>
        <div class="form-group">
            <label>Teléfono:</label>
            <input type="text" id="form-telefono" required>
        </div>
        <div class="form-group">
            <label>Email:</label>
            <input type="email" id="form-email" required>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

async function eliminarClienteAction(id) {
    if (!confirm('¿Seguro que desea eliminar este cliente?')) return;
    try {
        await eliminarCliente(id);
        cargarClientes();
        mostrarAlerta('Cliente eliminado correctamente', 'success');
    } catch (error) {
        mostrarAlerta('Error al eliminar: ' + error.message, 'error');
    }
}

// ===== PEDIDOS =====
async function cargarPedidos() {
    try {
        const pedidos = await obtenerPedidos();
        let html = '<table><thead><tr><th>ID</th><th>Cliente</th><th>Fecha</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>';
        
        pedidos.forEach(p => {
            const fecha = new Date(p.fechaPedido).toLocaleDateString('es-ES');
            html += `<tr>
                <td>${p.idPedido}</td>
                <td>${p.cliente ? p.cliente.nombre : 'N/A'}</td>
                <td>${fecha}</td>
                <td><span style="background: ${p.estado === 'entregado' ? '#d4edda' : '#fff3cd'}; padding: 5px 10px; border-radius: 3px;">${p.estado}</span></td>
                <td>
                    <button class="btn-edit" onclick="agregarProductoPedido(${p.idPedido})">+ Producto</button>
                    <button class="btn-delete" onclick="eliminarPedidoAction(${p.idPedido})">Eliminar</button>
                </td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        document.getElementById('pedidos-list').innerHTML = html;
    } catch (error) {
        console.error('Error cargando pedidos:', error);
    }
}

async function abrirFormularioPedido() {
    formularioActual = 'pedidos';
    idEnEdicion = null;
    const clientes = await obtenerClientes();
    let opciones = '';
    clientes.forEach(c => {
        opciones += `<option value="${c.idCliente}">${c.nombre}</option>`;
    });
    
    document.getElementById('modal-title').textContent = 'Nuevo Pedido';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Cliente:</label>
            <select id="form-cliente" required>${opciones}</select>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

async function agregarProductoPedido(idPedido) {
    formularioActual = 'pedidos-detalle';
    idEnEdicion = idPedido;
    const productos = await obtenerProductos();
    let opciones = '';
    productos.forEach(p => {
        opciones += `<option value="${p.idProducto}">${p.nombre} - Stock: ${p.stock}</option>`;
    });
    
    document.getElementById('modal-title').textContent = 'Agregar Producto al Pedido';
    document.getElementById('modal-body').innerHTML = `
        <div class="form-group">
            <label>Producto:</label>
            <select id="form-producto" required>${opciones}</select>
        </div>
        <div class="form-group">
            <label>Cantidad:</label>
            <input type="number" id="form-cantidad" min="1" required>
        </div>
    `;
    document.getElementById('modal').classList.add('active');
}

async function eliminarPedidoAction(id) {
    if (!confirm('¿Seguro que desea eliminar este pedido?')) return;
    try {
        const response = await fetch(`${API_BASE_URL}/pedidos/${id}`, { method: 'DELETE' });
        if (!response.ok) throw new Error('Error al eliminar');
        cargarPedidos();
        mostrarAlerta('Pedido eliminado correctamente', 'success');
    } catch (error) {
        mostrarAlerta('Error al eliminar: ' + error.message, 'error');
    }
}

// ===== ENTREGAS =====
async function cargarEntregas() {
    try {
        const entregas = await obtenerEntregas();
        let html = '<table><thead><tr><th>ID</th><th>Pedido</th><th>Fecha Entrega</th><th>Estado</th><th>Observaciones</th></tr></thead><tbody>';
        
        entregas.forEach(e => {
            const fecha = new Date(e.fechaEntrega).toLocaleDateString('es-ES');
            html += `<tr>
                <td>${e.idEntrega}</td>
                <td>${e.pedido ? e.pedido.idPedido : 'N/A'}</td>
                <td>${fecha}</td>
                <td><span style="background: ${e.estadoEntrega === 'entregado' ? '#d4edda' : '#fff3cd'}; padding: 5px 10px; border-radius: 3px;">${e.estadoEntrega}</span></td>
                <td>${e.observaciones || 'N/A'}</td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        document.getElementById('entregas-list').innerHTML = html;
    } catch (error) {
        console.error('Error cargando entregas:', error);
    }
}

// ===== MODAL Y FORMULARIOS =====
function cerrarModal() {
    document.getElementById('modal').classList.remove('active');
    idEnEdicion = null;
    formularioActual = '';
}

async function guardarFormulario(event) {
    event.preventDefault();
    try {
        if (formularioActual === 'proveedores') {
            const nombre = document.getElementById('form-nombre').value;
            const contacto = document.getElementById('form-contacto').value;
            const telefono = document.getElementById('form-telefono').value;
            const email = document.getElementById('form-email').value;
            
            if (idEnEdicion) {
                await actualizarProveedor(idEnEdicion, nombre, contacto, telefono, email);
                mostrarAlerta('Proveedor actualizado correctamente', 'success');
            } else {
                await crearProveedor(nombre, contacto, telefono, email);
                mostrarAlerta('Proveedor creado correctamente', 'success');
            }
            cerrarModal();
            cargarProveedores();
        } else if (formularioActual === 'productos') {
            const nombre = document.getElementById('form-nombre').value;
            const descripcion = document.getElementById('form-descripcion').value;
            const precio = document.getElementById('form-precio').value;
            const stock = document.getElementById('form-stock').value;
            const idProveedor = document.getElementById('form-proveedor').value;
            
            if (idEnEdicion) {
                await actualizarProducto(idEnEdicion, nombre, descripcion, precio, stock, idProveedor);
                mostrarAlerta('Producto actualizado correctamente', 'success');
            } else {
                await crearProducto(nombre, descripcion, precio, stock, idProveedor);
                mostrarAlerta('Producto creado correctamente', 'success');
            }
            cerrarModal();
            cargarProductos();
        } else if (formularioActual === 'clientes') {
            const nombre = document.getElementById('form-nombre').value;
            const direccion = document.getElementById('form-direccion').value;
            const telefono = document.getElementById('form-telefono').value;
            const email = document.getElementById('form-email').value;
            
            if (idEnEdicion) {
                await actualizarCliente(idEnEdicion, nombre, direccion, telefono, email);
                mostrarAlerta('Cliente actualizado correctamente', 'success');
            } else {
                await crearCliente(nombre, direccion, telefono, email);
                mostrarAlerta('Cliente creado correctamente', 'success');
            }
            cerrarModal();
            cargarClientes();
        } else if (formularioActual === 'pedidos') {
            const idCliente = document.getElementById('form-cliente').value;
            const nuevoPedido = await crearPedido(idCliente);
            mostrarAlerta('Pedido creado correctamente con ID: ' + nuevoPedido.idPedido, 'success');
            cerrarModal();
            cargarPedidos();
        } else if (formularioActual === 'pedidos-detalle') {
            const idProducto = document.getElementById('form-producto').value;
            const cantidad = document.getElementById('form-cantidad').value;
            await crearDetallePedido(idEnEdicion, idProducto, cantidad);
            mostrarAlerta('Producto agregado al pedido correctamente', 'success');
            cerrarModal();
            cargarPedidos();
        }
    } catch (error) {
        mostrarAlerta('Error: ' + error.message, 'error');
    }
}

// ===== UTILIDADES =====
function mostrarAlerta(mensaje, tipo) {
    const alert = document.createElement('div');
    alert.className = `alert alert-${tipo}`;
    alert.textContent = mensaje;
    document.body.insertBefore(alert, document.body.firstChild);
    
    setTimeout(() => {
        alert.remove();
    }, 3000);
}

// Cerrar modal al hacer clic fuera
document.addEventListener('click', function(event) {
    const modal = document.getElementById('modal');
    if (event.target === modal) {
        cerrarModal();
    }
});
