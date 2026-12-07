
package dev.rpmhub.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.eclipse.microprofile.jwt.JsonWebToken;

import dev.rpmhub.model.Pagamento;
import dev.rpmhub.model.PagamentoRequest;
import dev.rpmhub.model.PagamentoResponse;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PagamentoService {

    @Inject
    JsonWebToken jwt;

    private Long obterUsuarioId() {
        Object claim = jwt.getClaim("userId");

        if (claim == null) {
            throw new WebApplicationException(
                    "Usuário não identificado no token.",
                    Response.Status.UNAUTHORIZED
            );
        }

        try {
            return Long.valueOf(claim.toString());
        } catch (NumberFormatException e) {
            throw new WebApplicationException(
                    "Identificação do usuário inválida.",
                    Response.Status.UNAUTHORIZED
            );
        }
    }

    @Transactional
    public PagamentoResponse registrarPagamento(PagamentoRequest request) {

        if (request == null
                || request.pedidoId() == null
                || request.valor() == null
                || request.metodoPagamento() == null) {

            throw new WebApplicationException(
                    "Dados do pagamento incompletos.",
                    Response.Status.BAD_REQUEST
            );
        }

        if (request.pedidoId() <= 0
                || request.valor().compareTo(BigDecimal.ZERO) <= 0) {

            throw new WebApplicationException(
                    "Pedido e valor devem ser válidos.",
                    Response.Status.BAD_REQUEST
            );
        }

        Long usuarioId = obterUsuarioId();

        String metodo = request.metodoPagamento()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!metodo.equals("PIX")
                && !metodo.equals("CARTAO")
                && !metodo.equals("BOLETO")) {

            throw new WebApplicationException(
                    "Método de pagamento inválido.",
                    Response.Status.BAD_REQUEST
            );
        }

        Pagamento existente =
                Pagamento.find("pedidoId", request.pedidoId()).firstResult();

        if (existente != null) {
            throw new WebApplicationException(
                    "Este pedido já possui um pagamento registrado.",
                    Response.Status.CONFLICT
            );
        }

        Pagamento pagamento = new Pagamento(
                request.pedidoId(),
                usuarioId,
                request.valor(),
                metodo
        );

        // Simulação de processamento do pagamento.
        pagamento.setStatus("APROVADO");

        pagamento.persist();

        return PagamentoResponse.from(pagamento);
    }

    public PagamentoResponse buscarPagamento(Long id) {

        Pagamento pagamento = Pagamento.findById(id);

        if (pagamento == null) {
            throw new WebApplicationException(
                    "Pagamento não encontrado.",
                    Response.Status.NOT_FOUND
            );
        }

        verificarAcesso(pagamento);

        return PagamentoResponse.from(pagamento);
    }

    public List<PagamentoResponse> listarPagamentos() {

        return Pagamento.<Pagamento>listAll()
                .stream()
                .map(PagamentoResponse::from)
                .toList();
    }

    private void verificarAcesso(Pagamento pagamento) {

        if (jwt.getGroups().contains("ADMIN")) {
            return;
        }

        Long usuarioId = obterUsuarioId();

        if (!pagamento.getUsuarioId().equals(usuarioId)) {
            throw new jakarta.ws.rs.ForbiddenException(
                    "Você não tem permissão para acessar este pagamento."
            );
        }
    }
}
