package customerservice.dto;

public record CustomerResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String documento,
        String email,
        boolean activo
) { }
