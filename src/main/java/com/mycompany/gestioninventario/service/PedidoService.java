package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.ClienteDAO;
import com.mycompany.gestioninventario.DAO.PedidoDAO;
import com.mycompany.gestioninventario.model.entity.Cliente;
import com.mycompany.gestioninventario.model.entity.Pedido;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para operaciones de Pedido
 */
public class PedidoService {

    private final PedidoDAO dao = new PedidoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    /**
     * Crea un nuevo pedido
     */
    public Pedido crearPedido(Long idCliente, String estado) {
        Cliente cliente = clienteDAO.findById(idCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no encontrado con ID: " + idCliente);
        }

        Pedido pedido = new Pedido(cliente, LocalDateTime.now(), estado != null ? estado : "pendiente");
        return dao.create(pedido);
    }

    /**
     * Obtiene un pedido por ID
     */
    public Pedido obtenerPedido(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de pedido inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtiene todos los pedidos
     */
    public List<Pedido> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Obtiene pedidos por cliente
     */
    public List<Pedido> obtenerPedidosPorCliente(Long idCliente) {
        return dao.findByCliente(idCliente);
    }

    /**
     * Obtiene pedidos pendientes
     */
    public List<Pedido> obtenerPedidosPendientes() {
        return dao.findPending();
    }

    /**
     * Obtiene pedidos en proceso
     */
    public List<Pedido> obtenerPedidosEnProceso() {
        return dao.findInProcess();
    }

    /**
     * Obtiene pedidos entregados
     */
    public List<Pedido> obtenerPedidosEntregados() {
        return dao.findDelivered();
    }

    /**
     * Obtiene pedidos por estado
     */
    public List<Pedido> obtenerPedidosPorEstado(String estado) {
        return dao.findByEstado(estado);
    }

    /**
     * Actualiza el estado de un pedido
     */
    public Pedido actualizarEstadoPedido(Long id, String nuevoEstado) {
        Pedido pedido = dao.findById(id);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no encontrado con ID: " + id);
        }

        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }

        dao.updateEstado(id, nuevoEstado);
        return dao.findById(id);
    }

    /**
     * Elimina un pedido
     */
    public boolean eliminarPedido(Long id) {
        return dao.delete(id);
    }

    /**
     * Obtiene el total de pedidos
     */
    public long contarPedidos() {
        return dao.count();
    }
}
