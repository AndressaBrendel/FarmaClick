package dev.rpmhub.client;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import dev.rpmhub.model.PagamentoRequest;
import dev.rpmhub.model.PagamentoResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/pagamentos")
@RegisterRestClient(configKey = "pagamento-api")
@RegisterClientHeaders(ForwardAuthorizationHeaderFactory.class)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IPagamento {

    @POST
    PagamentoResponse registrarPagamento(PagamentoRequest request);
}
