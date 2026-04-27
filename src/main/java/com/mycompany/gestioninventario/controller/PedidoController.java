package com.mycompany.gestioninventario.controller;

import com.mycompany.gestioninventario.model.entity.Pedido;
import com.mycompany.gestioninventario.service.PedidoService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Controlador REST para operaciones con Pedidos
 */
@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoController {

    private final PedidoService service = new PedidoService();

    @GET
    public Response obtenerTodos() {
        try {
            List<Pedido> pedidos = service.obtenerTodos();
            return Response.ok(pedidos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener pedidos: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            Pedido pedido = service.obtenerPedido(id);
            if (pedido == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Pedido no encontrado").build();
            }
            return Response.ok(pedido).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("cliente/{idCliente}")
    public Response obtenerPorCliente(@PathParam("idCliente") Long idCliente) {
        try {
            List<Pedido> pedidos = service.obtenerPedidosPorCliente(idCliente);
            return Response.ok(pedidos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("estado/{estado}")
    public Response obtenerPorEstado(@PathParam("estado") String estado) {
        try {
            List<Pedido> pedidos = service.obtenerPedidosPorEstado(estado);
            return Response.ok(pedidos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("pendientes")
    public Response obtenerPendientes() {
        try {
            List<Pedido> pedidos = service.obtenerPedidosPendientes();
            return Response.ok(pedidos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @POST
    public Response crear(Pedido pedido) {
        try {
            Pedido created = service.crearPedido(
                    pedido.getCliente().getIdCliente(),
                    pedido.getEstado()
            );
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al crear pedido: " + ex.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}/estado/{estado}")
    public Response actualizarEstado(@PathParam("id") Long id, @PathParam("estado") String estado) {
        try {
            Pedido updated = service.actualizarEstadoPedido(id, estado);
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
            boolean deleted = service.eliminarPedido(id);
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
