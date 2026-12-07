
package dev.rpmhub.web;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.jwt.JsonWebToken;

import dev.rpmhub.model.Carrinho;
import dev.rpmhub.model.ItemCarrinho;
import dev.rpmhub.model.Medicamento;
import dev.rpmhub.model.Usuario;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/carrinhos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarrinhoResource {

    @Inject
    JsonWebToken jwt;

    private void verificarAcesso(Long usuarioId) {
        if (jwt.getGroups().contains("ADMIN")) return;

        Object userIdToken = jwt.getClaim("userId");

        if (userIdToken == null ||
                !usuarioId.equals(Long.valueOf(userIdToken.toString()))) {
            throw new ForbiddenException(
                    "Você não tem permissão para acessar este carrinho."
            );
        }
    }

    @GET
    @Path("/usuario/{usuarioId}")
    @RolesAllowed({"CLIENTE", "ADMIN"})
    @Transactional
    public Response consultar(@PathParam("usuarioId") Long usuarioId) {

        verificarAcesso(usuarioId);

        Usuario usuario = Usuario.findById(usuarioId);

        if (usuario == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Usuário não encontrado.")
                    .build();
        }

        Carrinho carrinho = Carrinho.find("usuario", usuario).firstResult();

        if (carrinho == null) {
            return Response.ok(List.of()).build();
        }

        List<ItemCarrinho> itens =
                ItemCarrinho.find("carrinho", carrinho).list();

        List<ItemCarrinhoResponse> respostas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemCarrinho item : itens) {
            Medicamento medicamento = item.getMedicamento();

            respostas.add(new ItemCarrinhoResponse(
                    item.getId(),
                    medicamento.getId(),
                    medicamento.getNome(),
                    medicamento.getPreco(),
                    item.getQuantidade()
            ));

            BigDecimal subtotal = medicamento.getPreco()
                    .multiply(BigDecimal.valueOf(item.getQuantidade()));

            total = total.add(subtotal);
        }

        return Response.ok(new CarrinhoResponse(respostas, total)).build();
    }

    @POST
    @Path("/usuario/{usuarioId}/itens")
    @Transactional
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response adicionar(
            @PathParam("usuarioId") Long usuarioId,
            AdicionarItemRequest dados) {

        verificarAcesso(usuarioId);

        if (dados == null || dados.medicamentoId == null ||
                dados.quantidade == null || dados.quantidade <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Informe um medicamento e uma quantidade válida.")
                    .build();
        }

        Usuario usuario = Usuario.findById(usuarioId);
        Medicamento medicamento = Medicamento.findById(dados.medicamentoId);

        if (usuario == null || medicamento == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Usuário ou medicamento não encontrado.")
                    .build();
        }

        if (dados.quantidade > medicamento.getQuantidadeEstoque()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Estoque insuficiente.")
                    .build();
        }

        Carrinho carrinho = Carrinho.find("usuario", usuario).firstResult();

        if (carrinho == null) {
            carrinho = new Carrinho();
            carrinho.setUsuario(usuario);
            carrinho.persist();
        }

        ItemCarrinho item = ItemCarrinho.find(
                "carrinho = ?1 and medicamento = ?2",
                carrinho, medicamento
        ).firstResult();

        int quantidadeAtual = item == null ? 0 : item.getQuantidade();

        if (quantidadeAtual + dados.quantidade >
                medicamento.getQuantidadeEstoque()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Quantidade solicitada maior que o estoque.")
                    .build();
        }

        if (item == null) {
            item = new ItemCarrinho();
            item.setCarrinho(carrinho);
            item.setMedicamento(medicamento);
            item.setQuantidade(dados.quantidade);
            item.persist();
        } else {
            item.setQuantidade(quantidadeAtual + dados.quantidade);
        }

        return Response.status(Response.Status.CREATED)
                .entity(new ItemCarrinhoResponse(
                        item.getId(),
                        medicamento.getId(),
                        medicamento.getNome(),
                        medicamento.getPreco(),
                        item.getQuantidade()
                ))
                .build();
    }

    @PUT
    @Path("/usuario/{usuarioId}/itens/{itemId}")
    @Transactional
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response atualizarQuantidade(
            @PathParam("usuarioId") Long usuarioId,
            @PathParam("itemId") Long itemId,
            AtualizarItemRequest dados) {

        verificarAcesso(usuarioId);

        if (dados == null || dados.quantidade == null ||
                dados.quantidade <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Informe uma quantidade válida.")
                    .build();
        }

        Usuario usuario = Usuario.findById(usuarioId);
        ItemCarrinho item = ItemCarrinho.findById(itemId);

        if (usuario == null || item == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Carrinho carrinho = Carrinho.find("usuario", usuario).firstResult();

        if (carrinho == null ||
                !item.getCarrinho().getId().equals(carrinho.getId())) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Medicamento medicamento = item.getMedicamento();

        if (dados.quantidade > medicamento.getQuantidadeEstoque()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Estoque insuficiente.")
                    .build();
        }

        item.setQuantidade(dados.quantidade);

        return Response.ok(new ItemCarrinhoResponse(
                item.getId(),
                medicamento.getId(),
                medicamento.getNome(),
                medicamento.getPreco(),
                item.getQuantidade()
        )).build();
    }

    @DELETE
    @Path("/usuario/{usuarioId}/itens/{itemId}")
    @Transactional
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public Response remover(
            @PathParam("usuarioId") Long usuarioId,
            @PathParam("itemId") Long itemId) {

        verificarAcesso(usuarioId);

        Usuario usuario = Usuario.findById(usuarioId);
        ItemCarrinho item = ItemCarrinho.findById(itemId);

        if (usuario == null || item == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Carrinho carrinho = Carrinho.find("usuario", usuario).firstResult();

        if (carrinho == null ||
                !item.getCarrinho().getId().equals(carrinho.getId())) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        item.delete();

        return Response.noContent().build();
    }

    public static class AdicionarItemRequest {
        public Long medicamentoId;
        public Integer quantidade;
    }

    public static class AtualizarItemRequest {
        public Integer quantidade;
    }

    public static class ItemCarrinhoResponse {
        public Long id;
        public Long medicamentoId;
        public String medicamentoNome;
        public BigDecimal preco;
        public Integer quantidade;

        public ItemCarrinhoResponse(
                Long id,
                Long medicamentoId,
                String medicamentoNome,
                BigDecimal preco,
                Integer quantidade) {
            this.id = id;
            this.medicamentoId = medicamentoId;
            this.medicamentoNome = medicamentoNome;
            this.preco = preco;
            this.quantidade = quantidade;
        }
    }

    public static class CarrinhoResponse {
        public List<ItemCarrinhoResponse> itens;
        public BigDecimal valorTotal;

        public CarrinhoResponse(
                List<ItemCarrinhoResponse> itens,
                BigDecimal valorTotal) {
            this.itens = itens;
            this.valorTotal = valorTotal;
        }
    }
}
