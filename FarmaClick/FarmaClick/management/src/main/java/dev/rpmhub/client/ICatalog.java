
package dev.rpmhub.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;

import dev.rpmhub.model.AtualizarStatusRequest;
import dev.rpmhub.model.PedidoResponse;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/pedidos")
@RegisterRestClient(configKey = "catalog-api")
@RegisterClientHeaders(ForwardAuthorizationHeaderFactory.class)
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ICatalog {

    @GET
    @Path("/{id}")
    PedidoResponse buscarPedido(@PathParam("id") Long id);

    @PUT
    @Path("/{id}/status")
    PedidoResponse atualizarStatus(
        @PathParam("id") Long id,
        AtualizarStatusRequest request
    );
}
