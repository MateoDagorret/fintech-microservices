package productservice.exception;

public class InvalidProductTypeException extends RuntimeException {
    public InvalidProductTypeException(String type) {
        super("Tipo de producto inválido: " + type + ". Valores permitidos: CAJA_DE_AHORRO, CUENTA_CORRIENTE");
    }
}
