package com.mycompany.gestioninventario.controller;

import com.mycompany.gestioninventario.model.entity.HistorialEntrega;
import com.mycompany.gestioninventario.service.HistorialEntregaService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Controlador REST para operaciones con HistorialEntrega
 */
@Path("/historial-entregas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HistorialEntregaController {

    private final HistorialEntregaService service = new HistorialEntregaService();

    @GET
    public Response obtenerTodos() {
        try {
            List<HistorialEntrega> entregas = service.obtenerTodos();
            return Response.ok(entregas).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener entregas: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            HistorialEntrega entrega = service.obtenerEntrega(id);
            if (entrega == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Entrega no encontrada").build();
            }
            return Response.ok(entrega).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("pedido/{idPedido}")
    public Response obtenerPorPedido(@PathParam("idPedido") Long idPedido) {
        try {
            List<HistorialEntrega> entregas = service.obtenerHistorialPedido(idPedido);
            return Response.ok(entregas).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("cliente/{idCliente}")
    public Response obtenerPorCliente(@PathParam("idCliente") Long idCliente) {
        try {
            List<HistorialEntrega> entregas = service.obtenerHistorialCliente(idCliente);
            return Response.ok(entregas).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("estado/{estado}")
    public Response obtenerPorEstado(@PathParam("estado") String estado) {
        try {
            List<HistorialEntrega> entregas = service.obtenerEntregasPorEstado(estado);
            return Response.ok(entregas).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @POST
    public Response crear(HistorialEntrega entrega) {
        try {
            HistorialEntrega created = service.registrarEntrega(
                    entrega.getPedido().getIdPedido(),
                    entrega.getEstadoEntrega(),
                    entrega.getObservaciones()
            );
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al registrar entrega: " + ex.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, HistorialEntrega entrega) {
        try {
            HistorialEntrega updated = service.actualizarEntrega(
                    id,
                    entrega.getEstadoEntrega(),
                    entrega.getObservaciones()
            );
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
            boolean deleted = service.eliminarEntrega(id);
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
