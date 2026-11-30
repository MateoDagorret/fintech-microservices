package customerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequestDTO(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El apellido es obligatorio") String apellido,
        @NotBlank(message = "El documento es obligatorio") String documento,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") String email,
        Boolean activo
) { }
