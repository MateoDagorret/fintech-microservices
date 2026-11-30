package productservice.controller;

import productservice.dto.ProductRequestDTO;
import productservice.dto.ProductResponseDTO;
import productservice.dto.ProductUpdateDTO;
import productservice.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
@Validated
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ProductResponseDTO>> findByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(productService.findByCustomerId(customerId));
    }

    @PostMapping
    public ResponseEntity<ProductResponseDTO> create(@Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> update(@PathVariable Long id,
                                                      @Valid @RequestBody ProductUpdateDTO request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/deposits")
    public ResponseEntity<ProductResponseDTO> deposit(@PathVariable Long id,
            @RequestParam @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount) {
        return ResponseEntity.ok(productService.deposit(id, amount));
    }

    @PostMapping("/{id}/withdrawals")
    public ResponseEntity<ProductResponseDTO> withdraw(@PathVariable Long id,
            @RequestParam @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount) {
        return ResponseEntity.ok(productService.withdraw(id, amount));
    }
}
