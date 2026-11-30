package productservice.config;

import productservice.entity.CajaDeAhorro;
import productservice.entity.CuentaCorriente;
import productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductDataSeeder implements CommandLineRunner {
    private final ProductRepository productRepository;

    public ProductDataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }
        productRepository.saveAll(List.of(
                new CajaDeAhorro("0000000000000000000101", new BigDecimal("152300.50"), 1L, new BigDecimal("30")),
                new CuentaCorriente("0000000000000000000102", new BigDecimal("8400.00"), 1L, new BigDecimal("50000")),
                new CajaDeAhorro("0000000000000000000103", new BigDecimal("0.00"), 2L, new BigDecimal("42")),
                new CuentaCorriente("0000000000000000000104", new BigDecimal("1250000.00"), 3L, new BigDecimal("200000"))
        ));
    }
}
