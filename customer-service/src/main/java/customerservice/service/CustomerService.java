package customerservice.service;

import customerservice.client.ProductClient;
import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.dto.ProductDTO;
import customerservice.entity.Customer;
import customerservice.exception.CustomerNotFoundException;
import customerservice.exception.ProductServiceException;
import customerservice.mapper.CustomerMapper;
import customerservice.repository.CustomerRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {
    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final ProductClient productClient;

    public CustomerService(CustomerRepository customerRepository,
                           CustomerMapper customerMapper,
                           ProductClient productClient) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
        this.productClient = productClient;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> findAll() {
        return customerRepository.findAll().stream().map(customerMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO findById(Long id) {
        return customerMapper.toResponse(getCustomerOrThrow(id));
    }

    @Transactional
    public CustomerResponseDTO create(CustomerRequestDTO dto) {
        Customer customer = customerMapper.toEntity(dto);
        customer.setId(null);
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponseDTO update(Long id, CustomerRequestDTO dto) {
        Customer customer = getCustomerOrThrow(id);
        customerMapper.updateEntity(customer, dto);
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> findProducts(Long customerId) {
        getCustomerOrThrow(customerId);
        try {
            return productClient.getProductsByCustomer(customerId);
        } catch (FeignException ex) {
            log.error("No se pudieron consultar los productos en product-service para el cliente {}", customerId, ex);
            throw new ProductServiceException(customerId, ex);
        }
    }

    private Customer getCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
