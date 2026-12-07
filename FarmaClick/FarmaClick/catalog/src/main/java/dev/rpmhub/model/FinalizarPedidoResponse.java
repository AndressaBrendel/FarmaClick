
package dev.rpmhub.model;

import java.math.BigDecimal;

public record FinalizarPedidoResponse(
        Long id,
        Long usuarioId,
        BigDecimal valorTotal,
        String status,
        PagamentoResponse pagamento
) {}
