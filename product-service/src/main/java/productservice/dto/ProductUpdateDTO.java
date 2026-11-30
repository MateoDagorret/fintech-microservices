package productservice.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductUpdateDTO(
        @PositiveOrZero(message = "La tasa de interés no puede ser negativa") BigDecimal tasaInteres,
        @PositiveOrZero(message = "El descubierto no puede ser negativo") BigDecimal descubierto,
        Boolean activa
) { }
