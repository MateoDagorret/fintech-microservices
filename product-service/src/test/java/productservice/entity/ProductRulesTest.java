package productservice.entity;

import productservice.exception.InsufficientBalanceException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductRulesTest {
    @Test
    void savingsAccountCannotWithdrawMoreThanItsBalance() {
        CajaDeAhorro product = new CajaDeAhorro("1", new BigDecimal("100.00"), 1L, BigDecimal.ZERO);
        assertThrows(InsufficientBalanceException.class,
                () -> product.extraer(new BigDecimal("100.01")));
        assertEquals(new BigDecimal("100.00"), product.getSaldo());
    }

    @Test
    void checkingAccountCanUseItsOverdraftLimit() {
        CuentaCorriente product = new CuentaCorriente(
                "2", new BigDecimal("100.00"), 1L, new BigDecimal("50.00"));
        product.extraer(new BigDecimal("130.00"));
        assertEquals(new BigDecimal("-30.00"), product.getSaldo());
    }
}
