package productservice.service;

import productservice.dto.ProductRequestDTO;
import productservice.dto.ProductResponseDTO;
import productservice.dto.ProductUpdateDTO;
import productservice.entity.CajaDeAhorro;
import productservice.entity.CuentaCorriente;
import productservice.entity.Product;
import productservice.exception.ProductNotFoundException;
import productservice.mapper.ProductMapper;
import productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final SecureRandom random = new SecureRandom();

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findAll() {
        return productRepository.findAll().stream().map(productMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        return productMapper.toResponse(getProductOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findByCustomerId(Long customerId) {
        return productRepository.findByCustomerId(customerId).stream()
                .map(productMapper::toResponse).toList();
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO dto) {
        Product product = productMapper.toEntity(dto);
        product.setNumero(generateAccountNumber());
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductUpdateDTO dto) {
        Product product = getProductOrThrow(id);
        productMapper.updateEntity(product, dto);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = getProductOrThrow(id);
        productRepository.delete(product);
    }

    @Transactional
    public ProductResponseDTO deposit(Long id, BigDecimal amount) {
        Product product = getProductOrThrow(id);
        product.depositar(amount);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponseDTO withdraw(Long id, BigDecimal amount) {
        Product product = getProductOrThrow(id);
        product.extraer(amount);
        return productMapper.toResponse(productRepository.save(product));
    }

    private Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private String generateAccountNumber() {
        String number;
        do {
            StringBuilder builder = new StringBuilder(22);
            builder.append(random.nextInt(9) + 1);
            for (int i = 1; i < 22; i++) {
                builder.append(random.nextInt(10));
            }
            number = builder.toString();
        } while (productRepository.existsByNumero(number));
        return number;
    }
}
