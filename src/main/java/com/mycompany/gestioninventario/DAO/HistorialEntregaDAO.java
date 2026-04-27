package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.HistorialEntrega;
import com.mycompany.gestioninventario.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

/**
 * DAO para la entidad HistorialEntrega
 */
public class HistorialEntregaDAO extends GenericDAO<HistorialEntrega, Long> {

    public HistorialEntregaDAO() {
        super(HistorialEntrega.class);
    }

    /**
     * Obtiene el historial de entregas de un pedido
     */
    public List<HistorialEntrega> findByPedido(Long idPedido) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT h FROM HistorialEntrega h WHERE h.pedido.idPedido = :idPedido ORDER BY h.fechaEntrega DESC");
            query.setParameter("idPedido", idPedido);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene entregas por estado
     */
    public List<HistorialEntrega> findByEstado(String estado) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT h FROM HistorialEntrega h WHERE h.estadoEntrega = :estado ORDER BY h.fechaEntrega DESC");
            query.setParameter("estado", estado);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene historial de entregas de un cliente
     */
    public List<HistorialEntrega> findByCliente(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT h FROM HistorialEntrega h WHERE h.pedido.cliente.idCliente = :idCliente ORDER BY h.fechaEntrega DESC");
            query.setParameter("idCliente", idCliente);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
