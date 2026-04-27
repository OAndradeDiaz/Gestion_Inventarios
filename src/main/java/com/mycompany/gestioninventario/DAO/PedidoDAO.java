package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.Pedido;
import com.mycompany.gestioninventario.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO para la entidad Pedido
 */
public class PedidoDAO extends GenericDAO<Pedido, Long> {

    public PedidoDAO() {
        super(Pedido.class);
    }

    /**
     * Obtiene pedidos por cliente
     */
    public List<Pedido> findByCliente(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT p FROM Pedido p WHERE p.cliente.idCliente = :idCliente ORDER BY p.fechaPedido DESC");
            query.setParameter("idCliente", idCliente);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene pedidos por estado
     */
    public List<Pedido> findByEstado(String estado) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT p FROM Pedido p WHERE p.estado = :estado ORDER BY p.fechaPedido DESC");
            query.setParameter("estado", estado);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene pedidos pendientes
     */
    public List<Pedido> findPending() {
        return findByEstado("pendiente");
    }

    /**
     * Obtiene pedidos entregados
     */
    public List<Pedido> findDelivered() {
        return findByEstado("entregado");
    }

    /**
     * Obtiene pedidos en proceso
     */
    public List<Pedido> findInProcess() {
        return findByEstado("en proceso");
    }

    /**
     * Actualiza el estado de un pedido
     */
    public void updateEstado(Long idPedido, String nuevoEstado) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Pedido pedido = em.find(Pedido.class, idPedido);
            if (pedido != null) {
                pedido.setEstado(nuevoEstado);
                em.merge(pedido);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al actualizar estado: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }
}
