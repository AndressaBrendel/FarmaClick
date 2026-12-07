
package dev.rpmhub.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        Long pedidoId,
        BigDecimal valor,
        String metodoPagamento,
        String status,
        LocalDateTime dataPagamento
) {}
