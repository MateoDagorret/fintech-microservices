package customerservice.dto;

import java.math.BigDecimal;

// Contrato JSON compartido con product-service. No es una entidad JPA.
public record ProductDTO(
        Long id,
        String tipo,
        String numero,
        BigDecimal saldo,
        boolean activa,
        Long customerId,
        BigDecimal tasaInteres,
        BigDecimal descubierto
) { }
