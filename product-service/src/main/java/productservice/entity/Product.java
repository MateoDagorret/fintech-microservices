package productservice.entity;

import productservice.exception.InvalidAmountException;
import productservice.exception.InsufficientBalanceException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "product_type")
public abstract class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 22)
    private String numero;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    protected Product() { }

    protected Product(String numero, BigDecimal saldo, Long customerId) {
        this.numero = numero;
        this.saldo = saldo == null ? BigDecimal.ZERO : saldo;
        this.customerId = customerId;
        this.activa = true;
    }

    public void depositar(BigDecimal importe) {
        validarImportePositivo(importe);
        this.saldo = this.saldo.add(importe);
    }

    public void extraer(BigDecimal importe) {
        validarImportePositivo(importe);
        BigDecimal disponible = saldoDisponibleParaExtraer();
        if (importe.compareTo(disponible) > 0) {
            throw new InsufficientBalanceException(id, importe, disponible);
        }
        this.saldo = this.saldo.subtract(importe);
    }

    private void validarImportePositivo(BigDecimal importe) {
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(importe);
        }
    }

    public abstract String getTipo();
    public abstract BigDecimal saldoDisponibleParaExtraer();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
}
