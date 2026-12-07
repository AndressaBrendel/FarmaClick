
package dev.rpmhub.model;

import java.math.BigDecimal;

public record PedidoResponse(
    Long id,
    Long usuarioId,
    BigDecimal valorTotal,
    String status
) {
}
