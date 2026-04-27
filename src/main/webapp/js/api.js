// Configuración de la API
const API_BASE_URL = 'http://localhost:8080/GestionInventarios/api';

// ===== FUNCIONES DE API =====

// Proveedores
async function obtenerProveedores() {
    try {
        const response = await fetch(`${API_BASE_URL}/proveedores`);
        if (!response.ok) throw new Error('Error al obtener proveedores');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function crearProveedor(nombre, contacto, telefono, email) {
    try {
        const response = await fetch(`${API_BASE_URL}/proveedores`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nombre, contacto, telefono, email })
        });
        if (!response.ok) throw new Error('Error al crear proveedor');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function actualizarProveedor(id, nombre, contacto, telefono, email) {
    try {
        const response = await fetch(`${API_BASE_URL}/proveedores/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nombre, contacto, telefono, email })
        });
        if (!response.ok) throw new Error('Error al actualizar proveedor');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function eliminarProveedor(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/proveedores/${id}`, {
            method: 'DELETE'
        });
        if (!response.ok) throw new Error('Error al eliminar proveedor');
        return true;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// Productos
async function obtenerProductos() {
    try {
        const response = await fetch(`${API_BASE_URL}/productos`);
        if (!response.ok) throw new Error('Error al obtener productos');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function crearProducto(nombre, descripcion, precio, stock, idProveedor) {
    try {
        const response = await fetch(`${API_BASE_URL}/productos`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                nombre,
                descripcion,
                precio: parseFloat(precio),
                stock: parseInt(stock),
                proveedor: { idProveedor }
            })
        });
        if (!response.ok) throw new Error('Error al crear producto');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function actualizarProducto(id, nombre, descripcion, precio, stock, idProveedor) {
    try {
        const response = await fetch(`${API_BASE_URL}/productos/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                nombre,
                descripcion,
                precio: parseFloat(precio),
                stock: parseInt(stock),
                proveedor: { idProveedor }
            })
        });
        if (!response.ok) throw new Error('Error al actualizar producto');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function eliminarProducto(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/productos/${id}`, {
            method: 'DELETE'
        });
        if (!response.ok) throw new Error('Error al eliminar producto');
        return true;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// Clientes
async function obtenerClientes() {
    try {
        const response = await fetch(`${API_BASE_URL}/clientes`);
        if (!response.ok) throw new Error('Error al obtener clientes');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function crearCliente(nombre, direccion, telefono, email) {
    try {
        const response = await fetch(`${API_BASE_URL}/clientes`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nombre, direccion, telefono, email })
        });
        if (!response.ok) throw new Error('Error al crear cliente');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function actualizarCliente(id, nombre, direccion, telefono, email) {
    try {
        const response = await fetch(`${API_BASE_URL}/clientes/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nombre, direccion, telefono, email })
        });
        if (!response.ok) throw new Error('Error al actualizar cliente');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function eliminarCliente(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/clientes/${id}`, {
            method: 'DELETE'
        });
        if (!response.ok) throw new Error('Error al eliminar cliente');
        return true;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// Pedidos
async function obtenerPedidos() {
    try {
        const response = await fetch(`${API_BASE_URL}/pedidos`);
        if (!response.ok) throw new Error('Error al obtener pedidos');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function crearPedido(idCliente, estado = 'pendiente') {
    try {
        const response = await fetch(`${API_BASE_URL}/pedidos`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                cliente: { idCliente },
                estado
            })
        });
        if (!response.ok) throw new Error('Error al crear pedido');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

async function actualizarEstadoPedido(id, estado) {
    try {
        const response = await fetch(`${API_BASE_URL}/pedidos/${id}/estado/${estado}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' }
        });
        if (!response.ok) throw new Error('Error al actualizar estado del pedido');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// Detalles de Pedido
async function obtenerDetallesPedido(idPedido) {
    try {
        const response = await fetch(`${API_BASE_URL}/detalles-pedido/pedido/${idPedido}`);
        if (!response.ok) throw new Error('Error al obtener detalles');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function crearDetallePedido(idPedido, idProducto, cantidad) {
    try {
        const response = await fetch(`${API_BASE_URL}/detalles-pedido`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                pedido: { idPedido },
                producto: { idProducto },
                cantidad: parseInt(cantidad)
            })
        });
        if (!response.ok) throw new Error('Error al agregar producto al pedido');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// Historial de Entregas
async function obtenerEntregas() {
    try {
        const response = await fetch(`${API_BASE_URL}/historial-entregas`);
        if (!response.ok) throw new Error('Error al obtener entregas');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function obtenerEntregasPorCliente(idCliente) {
    try {
        const response = await fetch(`${API_BASE_URL}/historial-entregas/cliente/${idCliente}`);
        if (!response.ok) throw new Error('Error al obtener entregas del cliente');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function registrarEntrega(idPedido, estado, observaciones) {
    try {
        const response = await fetch(`${API_BASE_URL}/historial-entregas`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                pedido: { idPedido },
                estadoEntrega: estado,
                observaciones
            })
        });
        if (!response.ok) throw new Error('Error al registrar entrega');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}
