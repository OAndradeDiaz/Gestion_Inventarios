package com.mycompany.gestioninventario.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidad HistorialEntrega - Registro histórico de entregas de pedidos
 */
@Entity
@Table(name = "historial_entregas")
public class HistorialEntrega implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrega")
    private Long idEntrega;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @Column(name = "fecha_entrega", nullable = false)
    private LocalDateTime fechaEntrega;

    @Column(name = "estado_entrega", nullable = false, length = 50)
    private String estadoEntrega;  // entregado, parcial, rechazado, etc.

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    // Constructores
    public HistorialEntrega() {
    }

    public HistorialEntrega(Pedido pedido, LocalDateTime fechaEntrega, String estadoEntrega, String observaciones) {
        this.pedido = pedido;
        this.fechaEntrega = fechaEntrega;
        this.estadoEntrega = estadoEntrega;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public Long getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(Long idEntrega) {
        this.idEntrega = idEntrega;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getEstadoEntrega() {
        return estadoEntrega;
    }

    public void setEstadoEntrega(String estadoEntrega) {
        this.estadoEntrega = estadoEntrega;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    @Override
    public String toString() {
        return "HistorialEntrega{" +
                "idEntrega=" + idEntrega +
                ", pedido=" + pedido.getIdPedido() +
                ", fechaEntrega=" + fechaEntrega +
                ", estadoEntrega='" + estadoEntrega + '\'' +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}
