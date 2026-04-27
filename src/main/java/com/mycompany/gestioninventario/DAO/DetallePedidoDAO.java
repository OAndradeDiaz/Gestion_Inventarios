package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.DetallePedido;
import com.mycompany.gestioninventario.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

/**
 * DAO para la entidad DetallePedido
 */
public class DetallePedidoDAO extends GenericDAO<DetallePedido, Long> {

    public DetallePedidoDAO() {
        super(DetallePedido.class);
    }

    /**
     * Obtiene detalles de un pedido específico
     */
    public List<DetallePedido> findByPedido(Long idPedido) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT d FROM DetallePedido d WHERE d.pedido.idPedido = :idPedido");
            query.setParameter("idPedido", idPedido);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene detalles por producto
     */
    public List<DetallePedido> findByProducto(Long idProducto) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT d FROM DetallePedido d WHERE d.producto.idProducto = :idProducto");
            query.setParameter("idProducto", idProducto);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
