package productservice.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(Long id, BigDecimal amount, BigDecimal available) {
        super("El producto " + id + " no tiene saldo disponible suficiente: se intentó extraer "
                + amount + " y hay disponible " + available);
    }
}
