package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.HistorialEntregaDAO;
import com.mycompany.gestioninventario.DAO.PedidoDAO;
import com.mycompany.gestioninventario.model.entity.HistorialEntrega;
import com.mycompany.gestioninventario.model.entity.Pedido;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para operaciones de HistorialEntrega
 */
public class HistorialEntregaService {

    private final HistorialEntregaDAO dao = new HistorialEntregaDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    /**
     * Registra una nueva entrega
     */
    public HistorialEntrega registrarEntrega(Long idPedido, String estadoEntrega, String observaciones) {
        Pedido pedido = pedidoDAO.findById(idPedido);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no encontrado con ID: " + idPedido);
        }

        if (estadoEntrega == null || estadoEntrega.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado de entrega no puede estar vacío");
        }

        HistorialEntrega entrega = new HistorialEntrega(pedido, LocalDateTime.now(), estadoEntrega, observaciones);
        return dao.create(entrega);
    }

    /**
     * Obtiene un historial de entrega por ID
     */
    public HistorialEntrega obtenerEntrega(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de entrega inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtiene todos los historiales de entrega
     */
    public List<HistorialEntrega> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Obtiene el historial de entregas de un pedido
     */
    public List<HistorialEntrega> obtenerHistorialPedido(Long idPedido) {
        return dao.findByPedido(idPedido);
    }

    /**
     * Obtiene entregas por estado
     */
    public List<HistorialEntrega> obtenerEntregasPorEstado(String estado) {
        return dao.findByEstado(estado);
    }

    /**
     * Obtiene el historial de entregas de un cliente
     */
    public List<HistorialEntrega> obtenerHistorialCliente(Long idCliente) {
        return dao.findByCliente(idCliente);
    }

    /**
     * Actualiza un historial de entrega
     */
    public HistorialEntrega actualizarEntrega(Long id, String estadoEntrega, String observaciones) {
        HistorialEntrega entrega = dao.findById(id);
        if (entrega == null) {
            throw new IllegalArgumentException("Entrega no encontrada con ID: " + id);
        }

        if (estadoEntrega != null && !estadoEntrega.trim().isEmpty()) {
            entrega.setEstadoEntrega(estadoEntrega);
        }
        if (observaciones != null && !observaciones.trim().isEmpty()) {
            entrega.setObservaciones(observaciones);
        }

        return dao.update(entrega);
    }

    /**
     * Elimina un historial de entrega
     */
    public boolean eliminarEntrega(Long id) {
        return dao.delete(id);
    }

    /**
     * Obtiene el total de entregas
     */
    public long contarEntregas() {
        return dao.count();
    }
}
