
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
) {
    public static PagamentoResponse from(Pagamento pagamento) {
        return new PagamentoResponse(
            pagamento.getId(),
            pagamento.getPedidoId(),
            pagamento.getValor(),
            pagamento.getMetodoPagamento(),
            pagamento.getStatus(),
            pagamento.getDataPagamento()
        );
    }
}
