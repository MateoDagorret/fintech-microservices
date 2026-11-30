package productservice.mapper;

import productservice.dto.ProductRequestDTO;
import productservice.dto.ProductResponseDTO;
import productservice.dto.ProductUpdateDTO;
import productservice.entity.CajaDeAhorro;
import productservice.entity.CuentaCorriente;
import productservice.entity.Product;
import productservice.exception.InvalidProductTypeException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProductMapper {
    public Product toEntity(ProductRequestDTO dto) {
        return switch (dto.tipo().trim().toUpperCase()) {
            case "CAJA_DE_AHORRO" -> new CajaDeAhorro(
                    null, dto.saldoInicial(), dto.customerId(),
                    dto.tasaInteres() == null ? BigDecimal.ZERO : dto.tasaInteres());
            case "CUENTA_CORRIENTE" -> new CuentaCorriente(
                    null, dto.saldoInicial(), dto.customerId(),
                    dto.descubierto() == null ? BigDecimal.ZERO : dto.descubierto());
            default -> throw new InvalidProductTypeException(dto.tipo());
        };
    }

    public ProductResponseDTO toResponse(Product product) {
        BigDecimal tasaInteres = null;
        BigDecimal descubierto = null;
        if (product instanceof CajaDeAhorro caja) {
            tasaInteres = caja.getTasaInteres();
        } else if (product instanceof CuentaCorriente corriente) {
            descubierto = corriente.getDescubierto();
        }
        return new ProductResponseDTO(product.getId(), product.getTipo(), product.getNumero(),
                product.getSaldo(), product.isActiva(), product.getCustomerId(),
                tasaInteres, descubierto);
    }

    public void updateEntity(Product product, ProductUpdateDTO dto) {
        if (product instanceof CajaDeAhorro caja && dto.tasaInteres() != null) {
            caja.setTasaInteres(dto.tasaInteres());
        } else if (product instanceof CuentaCorriente corriente && dto.descubierto() != null) {
            corriente.setDescubierto(dto.descubierto());
        }
        if (dto.activa() != null) {
            product.setActiva(dto.activa());
        }
    }
}
