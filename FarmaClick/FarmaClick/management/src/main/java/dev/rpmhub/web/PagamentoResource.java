
package dev.rpmhub.web;

import dev.rpmhub.model.PagamentoRequest;
import dev.rpmhub.model.PagamentoResponse;
import dev.rpmhub.service.PagamentoService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/pagamentos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PagamentoResource {

    @Inject
    PagamentoService pagamentoService;

    @POST
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public PagamentoResponse registrarPagamento(PagamentoRequest request) {
        return pagamentoService.registrarPagamento(request);
    }

    @GET
    @RolesAllowed("ADMIN")
    public List<PagamentoResponse> listarPagamentos() {
        return pagamentoService.listarPagamentos();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public PagamentoResponse buscarPagamento(@PathParam("id") Long id) {
        return pagamentoService.buscarPagamento(id);
    }
}
