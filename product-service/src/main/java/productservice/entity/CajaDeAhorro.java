package productservice.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CAJA_DE_AHORRO")
public class CajaDeAhorro extends Product {
    private BigDecimal tasaInteres = BigDecimal.ZERO;

    public CajaDeAhorro() { }

    public CajaDeAhorro(String numero, BigDecimal saldo, Long customerId, BigDecimal tasaInteres) {
        super(numero, saldo, customerId);
        this.tasaInteres = tasaInteres == null ? BigDecimal.ZERO : tasaInteres;
    }

    @Override
    public BigDecimal saldoDisponibleParaExtraer() {
        return getSaldo();
    }

    @Override
    public String getTipo() {
        return "CAJA_DE_AHORRO";
    }

    public void aplicarInteresMensual() {
        BigDecimal interes = getSaldo()
                .multiply(tasaInteres)
                .divide(new BigDecimal("1200"), 2, java.math.RoundingMode.HALF_UP);
        setSaldo(getSaldo().add(interes));
    }

    public BigDecimal getTasaInteres() { return tasaInteres; }
    public void setTasaInteres(BigDecimal tasaInteres) { this.tasaInteres = tasaInteres; }
}
