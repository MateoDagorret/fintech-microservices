package customerservice.mapper;

import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public Customer toEntity(CustomerRequestDTO dto) {
        Customer customer = new Customer(
                dto.nombre(), dto.apellido(), dto.documento(), dto.email());
        if (dto.activo() != null) {
            customer.setActivo(dto.activo());
        }
        return customer;
    }

    public CustomerResponseDTO toResponse(Customer customer) {
        return new CustomerResponseDTO(
                customer.getId(), customer.getNombre(), customer.getApellido(),
                customer.getDocumento(), customer.getEmail(), customer.isActivo());
    }

    public void updateEntity(Customer customer, CustomerRequestDTO dto) {
        customer.setNombre(dto.nombre());
        customer.setApellido(dto.apellido());
        customer.setDocumento(dto.documento());
        customer.setEmail(dto.email());
        if (dto.activo() != null) {
            customer.setActivo(dto.activo());
        }
    }
}
