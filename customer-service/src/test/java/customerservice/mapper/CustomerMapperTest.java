package customerservice.mapper;

import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.entity.Customer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerMapperTest {
    @Test
    void mapsCustomerToResponseDto() {
        Customer customer = new Customer("Ana", "López", "30111222", "ana@example.com");
        customer.setId(10L);
        CustomerResponseDTO dto = new CustomerMapper().toResponse(customer);
        assertEquals(10L, dto.id());
        assertEquals("30111222", dto.documento());
    }

    @Test
    void mapsRequestDtoToEntity() {
        CustomerRequestDTO dto = new CustomerRequestDTO(
                "Ana", "López", "30111222", "ana@example.com", true);
        Customer entity = new CustomerMapper().toEntity(dto);
        assertEquals("Ana", entity.getNombre());
        assertEquals("ana@example.com", entity.getEmail());
    }
}
