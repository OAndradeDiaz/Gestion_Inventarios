package com.mycompany.gestioninventario.controller;

import com.mycompany.gestioninventario.model.entity.DetallePedido;
import com.mycompany.gestioninventario.service.DetallePedidoService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para operaciones con DetallePedido
 */
@Path("/detalles-pedido")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DetallePedidoController {

    private final DetallePedidoService service = new DetallePedidoService();

    @GET
    public Response obtenerTodos() {
        try {
            List<DetallePedido> detalles = service.obtenerTodos();
            return Response.ok(detalles).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener detalles: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            DetallePedido detalle = service.obtenerDetalle(id);
            if (detalle == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Detalle no encontrado").build();
            }
            return Response.ok(detalle).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("pedido/{idPedido}")
    public Response obtenerPorPedido(@PathParam("idPedido") Long idPedido) {
        try {
            List<DetallePedido> detalles = service.obtenerDetallesPorPedido(idPedido);
            return Response.ok(detalles).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("producto/{idProducto}")
    public Response obtenerPorProducto(@PathParam("idProducto") Long idProducto) {
        try {
            List<DetallePedido> detalles = service.obtenerDetallesPorProducto(idProducto);
            return Response.ok(detalles).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("total-pedido/{idPedido}")
    public Response obtenerTotalPedido(@PathParam("idPedido") Long idPedido) {
        try {
            BigDecimal total = service.calcularTotalPedido(idPedido);
            Map<String, BigDecimal> response = new HashMap<>();
            response.put("total", total);
            return Response.ok(response).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @POST
    public Response crear(DetallePedido detalle) {
        try {
            DetallePedido created = service.crearDetalle(
                    detalle.getPedido().getIdPedido(),
                    detalle.getProducto().getIdProducto(),
                    detalle.getCantidad()
            );
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al crear detalle: " + ex.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, DetallePedido detalle) {
        try {
            DetallePedido updated = service.actualizarDetalle(id, detalle.getCantidad());
            return Response.ok(updated).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al actualizar: " + ex.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") Long id) {
        try {
            boolean deleted = service.eliminarDetalle(id);
            if (deleted) {
                return Response.noContent().build();
            } else {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al eliminar: " + ex.getMessage()).build();
        }
    }
}
