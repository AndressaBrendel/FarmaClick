
package dev.rpmhub.model;

import java.math.BigDecimal;

public record PagamentoRequest(
        Long pedidoId,
        BigDecimal valor,
        String metodoPagamento
) {}
