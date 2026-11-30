package productservice.dto;

import java.math.BigDecimal;

public record ProductResponseDTO(
        Long id,
        String tipo,
        String numero,
        BigDecimal saldo,
        boolean activa,
        Long customerId,
        BigDecimal tasaInteres,
        BigDecimal descubierto
) { }
