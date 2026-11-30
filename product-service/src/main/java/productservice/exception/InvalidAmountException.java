package productservice.exception;

import java.math.BigDecimal;

public class InvalidAmountException extends RuntimeException {
    public InvalidAmountException(BigDecimal amount) {
        super("El importe debe ser mayor que cero. Valor recibido: " + amount);
    }
}
