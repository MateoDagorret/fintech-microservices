package productservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotBlank(message = "El tipo de producto es obligatorio") String tipo,
        @NotNull(message = "El customerId es obligatorio") @Positive(message = "El customerId debe ser positivo") Long customerId,
        @NotNull(message = "El saldo inicial es obligatorio") @PositiveOrZero(message = "El saldo inicial no puede ser negativo") BigDecimal saldoInicial,
        @PositiveOrZero(message = "La tasa de interés no puede ser negativa") BigDecimal tasaInteres,
        @PositiveOrZero(message = "El descubierto no puede ser negativo") BigDecimal descubierto
) { }
