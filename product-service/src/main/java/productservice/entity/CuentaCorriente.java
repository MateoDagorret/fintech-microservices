package productservice.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CUENTA_CORRIENTE")
public class CuentaCorriente extends Product {
    private BigDecimal descubierto = BigDecimal.ZERO;

    public CuentaCorriente() { }

    public CuentaCorriente(String numero, BigDecimal saldo, Long customerId, BigDecimal descubierto) {
        super(numero, saldo, customerId);
        this.descubierto = descubierto == null ? BigDecimal.ZERO : descubierto;
    }

    @Override
    public BigDecimal saldoDisponibleParaExtraer() {
        return getSaldo().add(descubierto);
    }

    @Override
    public String getTipo() {
        return "CUENTA_CORRIENTE";
    }

    public BigDecimal getDescubierto() { return descubierto; }
    public void setDescubierto(BigDecimal descubierto) { this.descubierto = descubierto; }
}
