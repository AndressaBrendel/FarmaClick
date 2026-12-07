
package dev.rpmhub.web;

import dev.rpmhub.client.IPagamento;
import dev.rpmhub.model.*;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoResource {

    @Inject
    JsonWebToken jwt;

    @Inject
    @RestClient
    IPagamento pagamentoClient;

    private void verificarAcesso(Long usuarioId) {
        if (jwt.getGroups().contains("ADMIN")) {
            return;
        }

        Object userIdClaim = jwt.getClaim("userId");

        if (userIdClaim == null
                || !Long.valueOf(usuarioId).equals(
                        Long.valueOf(userIdClaim.toString()))) {
            throw new ForbiddenException(
                    "Você não tem permissão para acessar este pedido."
            );
        }
    }

    private Pedido criarPedidoDoCarrinho(Long usuarioId) {

        Usuario usuario = Usuario.findById(usuarioId);

        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado.");
        }

        Carrinho carrinho = Carrinho.find("usuario", usuario).firstResult();

        if (carrinho == null) {
            throw new NotFoundException("Carrinho não encontrado.");
        }

        List<ItemCarrinho> itensCarrinho =
                ItemCarrinho.find("carrinho", carrinho).list();

        if (itensCarrinho.isEmpty()) {
            throw new BadRequestException("O carrinho está vazio.");
        }

        for (ItemCarrinho item : itensCarrinho) {
            Medicamento medicamento = item.getMedicamento();

            if (medicamento.getQuantidadeEstoque() < item.getQuantidade()) {
                throw new BadRequestException(
                        "Estoque insuficiente para: " + medicamento.getNome()
                );
            }
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setStatus("PENDENTE");
        pedido.setValorTotal(BigDecimal.ZERO);
        pedido.persist();

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemCarrinho item : itensCarrinho) {

            Medicamento medicamento = item.getMedicamento();

            ItemPedido itemPedido = new ItemPedido();
            itemPedido.setPedido(pedido);
            itemPedido.setMedicamento(medicamento);
            itemPedido.setQuantidade(item.getQuantidade());
            itemPedido.setPrecoUnitario(medicamento.getPreco());
            itemPedido.persist();

            BigDecimal subtotal = medicamento.getPreco()
                    .multiply(BigDecimal.valueOf(item.getQuantidade()));

            valorTotal = valorTotal.add(subtotal);

            medicamento.setQuantidadeEstoque(
                    medicamento.getQuantidadeEstoque()
                            - item.getQuantidade()
            );
        }

        pedido.setValorTotal(valorTotal);

        return pedido;
    }

    private void limparCarrinho(Long usuarioId) {
        Usuario usuario = Usuario.findById(usuarioId);

        Carrinho carrinho = Carrinho.find("usuario", usuario).firstResult();

        if (carrinho != null) {
            List<ItemCarrinho> itens =
                    ItemCarrinho.find("carrinho", carrinho).list();

            for (ItemCarrinho item : itens) {
                item.delete();
            }
        }
    }

    private void devolverEstoque(Pedido pedido) {
        List<ItemPedido> itens =
                ItemPedido.find("pedido", pedido).list();

        for (ItemPedido item : itens) {
            Medicamento medicamento = item.getMedicamento();

            medicamento.setQuantidadeEstoque(
                    medicamento.getQuantidadeEstoque()
                            + item.getQuantidade()
            );
        }
    }

    @POST
    @Path("/usuario/{usuarioId}")
    @Transactional
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response criarPedido(@PathParam("usuarioId") Long usuarioId) {

        verificarAcesso(usuarioId);

        Pedido pedido = criarPedidoDoCarrinho(usuarioId);

        limparCarrinho(usuarioId);

        return Response.status(Response.Status.CREATED)
                .entity(pedido)
                .build();
    }

    @POST
    @Path("/usuario/{usuarioId}/finalizar")
    @Transactional
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response finalizarPedido(
            @PathParam("usuarioId") Long usuarioId,
            FinalizarPedidoRequest dados) {

        verificarAcesso(usuarioId);

        if (dados == null || dados.metodoPagamento() == null
                || dados.metodoPagamento().isBlank()) {
            throw new BadRequestException(
                    "Informe o método de pagamento."
            );
        }

        String metodo = dados.metodoPagamento()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!Set.of("PIX", "CARTAO", "BOLETO").contains(metodo)) {
            throw new BadRequestException("Método de pagamento inválido.");
        }

        Pedido pedido = criarPedidoDoCarrinho(usuarioId);

        PagamentoRequest pagamentoRequest = new PagamentoRequest(
                pedido.getId(),
                pedido.getValorTotal(),
                metodo
        );

        PagamentoResponse pagamento =
                pagamentoClient.registrarPagamento(pagamentoRequest);

        if (pagamento == null || pagamento.status() == null) {
            throw new WebApplicationException(
                    "Não foi possível confirmar o pagamento.",
                    Response.Status.BAD_GATEWAY
            );
        }

        if ("APROVADO".equalsIgnoreCase(pagamento.status())) {
            pedido.setStatus("PAGO");
            limparCarrinho(usuarioId);
        } else {
            devolverEstoque(pedido);
            pedido.setStatus("CANCELADO");
        }

        return Response.status(Response.Status.CREATED)
                .entity(new FinalizarPedidoResponse(
                        pedido.getId(),
                        pedido.getUsuario().getId(),
                        pedido.getValorTotal(),
                        pedido.getStatus(),
                        pagamento
                ))
                .build();
    }

    @GET
    @Path("/usuario/{usuarioId}")
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response listarPorUsuario(
            @PathParam("usuarioId") Long usuarioId) {

        verificarAcesso(usuarioId);

        Usuario usuario = Usuario.findById(usuarioId);

        if (usuario == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Usuário não encontrado.")
                    .build();
        }

        List<Pedido> pedidos = Pedido.find("usuario", usuario).list();

        return Response.ok(pedidos).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response buscarPorId(@PathParam("id") Long id) {

        Pedido pedido = Pedido.findById(id);

        if (pedido == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Pedido não encontrado.")
                    .build();
        }

        verificarAcesso(pedido.getUsuario().getId());

        PedidoResponse resposta = new PedidoResponse(
                pedido.getId(),
                pedido.getUsuario().getId(),
                pedido.getValorTotal(),
                pedido.getStatus()
        );

        return Response.ok(resposta).build();
    }

    @PUT
    @Path("/{id}/status")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response atualizarStatus(
            @PathParam("id") Long id,
            AtualizarStatusRequest dados) {

        Pedido pedido = Pedido.findById(id);

        if (pedido == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Pedido não encontrado.")
                    .build();
        }

        if (dados == null || dados.status == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Informe o novo status.")
                    .build();
        }

        Set<String> statusPermitidos = Set.of(
                "PENDENTE",
                "EM_PROCESSAMENTO",
                "PAGO",
                "CONCLUIDO",
                "CANCELADO"
        );

        String novoStatus = dados.status.toUpperCase();

        if (!statusPermitidos.contains(novoStatus)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status inválido.")
                    .build();
        }

        pedido.setStatus(novoStatus);

        PedidoResponse resposta = new PedidoResponse(
                pedido.getId(),
                pedido.getUsuario().getId(),
                pedido.getValorTotal(),
                pedido.getStatus()
        );

        return Response.ok(resposta).build();
    }

    public static class AtualizarStatusRequest {
        public String status;
    }
}
